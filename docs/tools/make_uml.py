#!/usr/bin/env python3
"""Writes the UML class diagrams as PlantUML files (.puml) and draws them as PNG pictures.

Usage: python docs/tools/make_uml.py <classes-dir> <out-dir> [plantuml.jar]
Needs `javap` (JDK). With a plantuml.jar (and Graphviz) it also draws the PNG pictures.
The diagrams are read from the compiled classes, so they always match the code.
"""
import re
import subprocess
import sys
from pathlib import Path

CLASSES = Path(sys.argv[1])
OUT = Path(sys.argv[2])
PLANTUML = sys.argv[3] if len(sys.argv) > 3 else None
OUT.mkdir(parents=True, exist_ok=True)

# Each diagram lists classes; a name also brings its nested classes, unless it ends with "!".
# A class may be drawn again in a later diagram (like AbstractPassive) to show the parent.
# The groups are small so that each diagram fits on one page and stays readable.
P = "model.skill.Passives$"
DIAGRAMS = {
    "01-dragons": [
        "model.dragon.DragonSpecies", "model.dragon.OwnedDragon", "model.dragon.DragonClass",
        "model.dragon.Stat", "model.dragon.Tier"],
    "02-moves-and-rules": [
        "model.skill.Move", "model.skill.MoveKind", "model.GameRules"],
    "03-move-effects": [
        "model.skill.MoveEffect", "model.skill.BaseMoveEffect", "model.skill.DotEffect",
        "model.skill.StatDebuffEffect", "model.skill.SelfBuffEffect", "model.skill.HealSelfEffect",
        "model.skill.EffectFactory"],
    "04-passives-1": [
        "model.skill.PassiveSkill", "model.skill.AbstractPassive", "model.skill.PassiveFactory",
        "model.skill.Passives!", P + "Aura", P + "Conductor", P + "DamageReduction", P + "DamageUp",
        P + "DebuffImmunity", P + "DefStack"],
    "05-passives-2": [
        "model.skill.AbstractPassive", P + "FasterAttack", P + "FlatBonus", P + "LowHpDefense",
        P + "NeverDodged", P + "NoPassive", P + "PoisonSignature", P + "SurviveOnce"],
    "06-items": [
        "model.item.Item", "model.item.HealItem", "model.item.ReloadItem", "model.item.BuffItem",
        "model.item.CleanseItem", "model.item.ItemType"],
    "07-players-and-bots": [
        "model.player.Player", "model.player.BotPlayer", "model.player.Difficulty",
        "bot.BotStrategy", "bot.RandomBotStrategy", "bot.GreedyBotStrategy", "bot.SmartBotStrategy",
        "bot.BotFactory", "bot.BotSupport"],
    "08-battle-engine": [
        "battle.BattleSession", "battle.BattleEngine", "battle.BattleAction", "battle.Side"],
    "09-combatant-and-damage": [
        "battle.Combatant", "battle.StatModifier", "battle.DotType", "battle.AttackContext",
        "battle.DamageCalculator", "battle.TypeChart"],
    "10-battle-log-and-field": [
        "battle.BattleEvent", "battle.EventType", "battle.BattleLog",
        "model.field.Battlefield", "model.field.BattlefieldType"],
    "11-data": [
        "data.DragonRepository", "data.GachaService", "data.Profile", "data.SaveManager"],
    "12-gui-window": [
        "app.Main", "fx.FxApp", "fx.GameWindow", "fx.GameContext", "fx.ScreenPane", "fx.MatchSetup",
        "fx.Dialogs", "fx.MenuScreen", "fx.HowToScreen"],
    "13-gui-collection-screens": [
        "fx.ScreenPane", "fx.EggScreen", "fx.CollectionScreen", "fx.TeamSelectScreen"],
    "14-gui-field-select-screen": [
        "fx.ScreenPane", "fx.FieldSelectScreen"],
    "15-gui-battle-screen": [
        "fx.BattleScreen"],
    "16-gui-widgets": [
        "fx.RetroButton", "fx.RetroPanel", "fx.TileScroll", "fx.MessageBox", "fx.DragonTile",
        "fx.DragonDetailPane"],
    "17-gui-arena": [
        "fx.Arena"],
    "18-gui-drawing-and-sound": [
        "fx.SpriteFactory", "fx.BackgroundFactory", "fx.Draw", "fx.TextMeasure", "fx.SoundPlayer",
        "fx.Theme"],
}

PKG = re.compile(r"\b(?:[a-z_][a-z0-9_]*\.)+(?=[A-Z])")
HEADER = re.compile(r"^(.*?)\b(class|interface) (\S+?)(?: extends (.+?))?(?: implements (.+?))? \{$")
MEMBER = re.compile(r"^\s+(.*?)([\w$]+)(\(.*?\))?(?: throws .*)?;$")
VISIBILITY = {"public": "+", "private": "-", "protected": "#"}


def short(text):
    """Drops package names: java.util.ArrayList<httyd.x.Foo> -> ArrayList<Foo>."""
    return PKG.sub("", text).replace("$", ".")


def all_classes():
    names = []
    for f in sorted(CLASSES.rglob("*.class")):
        name = ".".join(f.relative_to(CLASSES).with_suffix("").parts)
        if not re.search(r"\$\d", name):  # skip anonymous classes
            names.append(name)
    return names


def javap(names):
    text = subprocess.run(["javap", "-p", "-cp", str(CLASSES)] + names,
                          capture_output=True, text=True, check=True).stdout
    return [block for block in text.split("Compiled from") if "{" in block]


def to_puml(block):
    lines = [l for l in block.splitlines() if l.strip()]
    head = next(l for l in lines if l.rstrip().endswith("{"))
    mods, kind, name, parent, ifaces = HEADER.match(head.strip()).groups()
    if kind == "class" and "abstract" in mods:
        kind = "abstract class"
    simple = name.split(".")[-1].split("$")[-1]
    package, label = name.rsplit(".", 1)[0], short(name)
    out = [f"{kind} {label} {{"]
    for line in lines[lines.index(head) + 1:]:
        m = MEMBER.match(line)
        if not m or "$" in m.group(2) or line.strip() == "static {};":
            continue  # lambdas, synthetic members and the static block are not drawn
        words, member, params = m.groups()
        if params and "java.lang.Object" in params and sum(f" {member}(" in l for l in lines) > 1:
            continue  # bridge method the compiler adds for generics (compareTo(Object))
        words = words.split()
        vis = next((VISIBILITY[w] for w in words if w in VISIBILITY), "~")
        flags = "".join(f"{{{w}}} " for w in ("static", "abstract") if w in words)
        if kind == "interface":
            flags = flags.replace("{abstract} ", "")
        rest = [w for w in words if w not in VISIBILITY and w not in
                ("static", "abstract", "final", "synchronized", "native", "transient", "volatile", "default")]
        typ = short(" ".join(rest))
        if params is None:
            out.append(f"{vis} {flags}{typ} {member}")
        elif member.split(".")[-1] == name.split(".")[-1]:  # constructor
            args = short(params[1:-1]).replace(", ", ",")
            out.append(f"{vis} <<Create>> {simple}({args})")
        else:
            args = short(params[1:-1]).replace(", ", ",")
            out.append(f"{vis} {flags}{typ} {member}({args})")
    out.append("}")

    def ref(t):
        return short(t.split("<")[0].strip())

    arrows = []
    if parent and parent != "java.lang.Object" and not parent.startswith("java.lang.Record"):
        for p in parent.split(","):
            arrows.append(f"{ref(p)} <|-- {label}")
    if ifaces:
        for i in re.split(r",(?![^<]*>)", ifaces):
            arrows.append(f"{ref(i)} <|.. {label}")
    return package, "\n".join(out), arrows


every = all_classes()
listed = set()
for key, tops in DIAGRAMS.items():
    names = []
    for top in tops:
        full = "httyd." + top.rstrip("!")
        names += [n for n in every if n == full or (not top.endswith("!") and n.startswith(full + "$"))]
    listed.update(names)
    packages, arrows = [], []  # [package, [class bodies]] in first-seen order
    for block in javap(names):
        package, body, arr = to_puml(block)
        if not packages or packages[-1][0] != package:
            packages.append([package, []])
        packages[-1][1].append(body)
        arrows += arr
    # "separator none" lets a nested class be called Passives.Aura without PlantUML reading
    # Passives as a package; the real packages are drawn with package blocks instead.
    text = "@startuml\nset separator none\n\n"
    for package, bodies in packages:
        text += f"package {package} {{\n\n" + "\n\n".join(bodies) + "\n}\n\n"
    text += "\n".join(arrows) + "\n"
    # A parent with many children would put them all in one very wide row; hidden links
    # stack the second half under the first half, so the diagram fits a page better.
    children = {}
    for a in arrows:
        parent, child = a.split(" <|")[0], a.split(" ")[-1]
        children.setdefault(parent, []).append(child)
    for kids in children.values():
        half = (len(kids) + 1) // 2
        if len(kids) > 3:
            for i in range(len(kids) - half):
                text += f"{kids[i]} -[hidden]down- {kids[i + half]}\n"
    text += "@enduml\n"
    puml = OUT / f"{key}.puml"
    puml.write_text(text, encoding="utf-8")
    print("wrote", puml)

missing = [n for n in every if n not in listed and not n.startswith("httyd.app.Launcher")]
assert not missing, f"classes in no diagram: {missing}"

if PLANTUML:
    subprocess.run(["java", "-DPLANTUML_LIMIT_SIZE=16384", "-jar", PLANTUML, "-tpng", str(OUT / "*.puml")], check=True)

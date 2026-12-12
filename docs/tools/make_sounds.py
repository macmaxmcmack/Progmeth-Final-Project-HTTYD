"""Writes the game's sound effects as small WAV files into src/main/resources/sounds/.

The tones are the same simple chiptune sounds the game used to synthesise in Java at start-up.
Run from the project folder:  python docs/tools/make_sounds.py
"""
import math
import os
import random
import struct
import wave

RATE = 22050
OUT = os.path.join("src", "main", "resources", "sounds")


class Tone:
    def __init__(self):
        self.samples = []
        self.noise = random.Random(1)

    def note(self, freq, seconds, wave_type, volume):
        self.sweep(freq, freq, seconds, wave_type, volume)

    def sweep(self, start, end, seconds, wave_type, volume):
        n = int(seconds * RATE)
        phase = 0.0
        for i in range(n):
            p = i / n
            phase += (start + (end - start) * p) / RATE
            frac = phase - math.floor(phase)
            if wave_type == "sine":
                v = math.sin(phase * 2 * math.pi)
            elif wave_type == "square":
                v = 1 if frac < 0.5 else -1
            elif wave_type == "triangle":
                v = 4 * abs(frac - 0.5) - 1
            elif wave_type == "saw":
                v = 2 * frac - 1
            else:
                v = self.noise.random() * 2 - 1
            envelope = min(1.0, p * 20) * min(1.0, (1 - p) * 6)
            self.samples.append(int(v * envelope * volume * 12000))

    def save(self, name):
        with wave.open(os.path.join(OUT, name + ".wav"), "wb") as f:
            f.setnchannels(1)
            f.setsampwidth(2)
            f.setframerate(RATE)
            f.writeframes(b"".join(struct.pack("<h", s) for s in self.samples))


def effects():
    t = Tone(); t.note(880, 0.05, "square", 0.4); t.save("click")
    t = Tone(); t.sweep(300, 90, 0.12, "noise", 0.7); t.note(160, 0.06, "square", 0.5); t.save("hit")
    t = Tone(); t.sweep(700, 120, 0.16, "noise", 0.8); t.note(520, 0.07, "square", 0.6); t.note(780, 0.1, "square", 0.6); t.save("crit")
    t = Tone(); t.sweep(400, 1200, 0.14, "sine", 0.5); t.save("dodge")
    t = Tone(); [t.note(f, d, "square", 0.4) for f, d in ((523, 0.08), (659, 0.08), (784, 0.14))]; t.save("heal")
    t = Tone(); t.sweep(500, 80, 0.5, "square", 0.5); t.save("faint")
    t = Tone(); [t.note(f, 0.13, "square", 0.45) for f in (523, 659, 784, 1047)]; t.note(1047, 0.35, "square", 0.45); t.save("win")
    t = Tone(); [t.note(f, 0.22, "triangle", 0.5) for f in (392, 349, 311, 262)]; t.save("lose")
    t = Tone(); t.note(200, 0.03, "noise", 0.8); t.note(140, 0.05, "noise", 0.6); t.save("egg_crack")
    t = Tone(); t.sweep(300, 1500, 0.25, "square", 0.4); t.note(1319, 0.2, "square", 0.4); t.save("egg_open")
    t = Tone(); t.sweep(200, 1400, 0.35, "saw", 0.5); t.sweep(1400, 100, 0.25, "noise", 0.7); t.save("ultimate")
    t = Tone(); t.note(330, 0.07, "triangle", 0.5); t.note(247, 0.1, "triangle", 0.5); t.save("status")


def music():
    t = Tone()
    chords = [(262, 330, 392), (220, 262, 330), (175, 220, 262), (196, 247, 294)]
    for bar in range(8):
        chord = chords[bar % 4]
        for i in range(8):
            t.note(chord[i % 3] * (2 if i >= 6 else 1), 0.18, "triangle", 0.28)
    t.save("music")


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    effects()
    music()
    print("wrote", len(os.listdir(OUT)), "files to", OUT)

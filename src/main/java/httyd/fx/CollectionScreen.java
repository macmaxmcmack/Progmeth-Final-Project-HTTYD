package httyd.fx;

import httyd.model.dragon.OwnedDragon;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The collection screen: shows every owned dragon. Clicking one shows its details.
 */
public class CollectionScreen extends ScreenPane {
    private final TileScroll scroll = new TileScroll();
    private final DragonDetailPane detail;
    private final Label infoLabel = new Label();
    private final List<DragonTile> tiles = new ArrayList<>();
    private OwnedDragon selected;

    /**
     * @param window  the game window
     * @param context the shared game objects
     */
    public CollectionScreen(GameWindow window, GameContext context) {
        super(window, context);
        detail = new DragonDetailPane(context.getRepository());
        content.setTop(header("Dragon Collection", "Main Menu", () -> window.showMenu()));

        infoLabel.setTextFill(Theme.PAPER);
        infoLabel.setFont(Theme.font(15, false));
        VBox left = new VBox(8, infoLabel, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        HBox.setHgrow(left, Priority.ALWAYS);

        HBox center = new HBox(18, left, detail);
        center.setPadding(new Insets(4, 24, 18, 24));
        content.setCenter(center);
    }

    @Override
    public void onShow() {
        selected = null;
        rebuild();
    }

    private void rebuild() {
        List<OwnedDragon> dragons = context.getProfile().getDragons();
        // OwnedDragon implements Comparable: rarest tier first, then by name
        Collections.sort(dragons);
        tiles.clear();
        for (OwnedDragon dragon : dragons) {
            tiles.add(new DragonTile(dragon, () -> onTileClicked(dragon)));
        }
        scroll.setTiles(tiles);
        refreshState();
    }

    private void refreshState() {
        for (DragonTile tile : tiles) {
            tile.setSelected(selected != null && tile.getDragon().getId() == selected.getId());
        }
        detail.setDragon(selected);
        infoLabel.setText("Dragons: " + context.getProfile().getDragons().size() + "  |  Coins: "
                + context.getProfile().getCoins());
    }

    private void onTileClicked(OwnedDragon dragon) {
        context.getSound().play(SoundPlayer.Sound.CLICK);
        selected = dragon;
        refreshState();
    }
}

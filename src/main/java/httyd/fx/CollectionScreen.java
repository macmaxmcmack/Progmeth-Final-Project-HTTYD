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
        detail = new DragonDetailPane(getContext().getRepository());
        getContent().setTop(header("Dragon Collection", "Main Menu", () -> getWindow().showMenu()));

        infoLabel.setTextFill(Theme.PAPER);
        infoLabel.setFont(Theme.font(15, false));
        VBox left = new VBox(8, infoLabel, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);
        HBox.setHgrow(left, Priority.ALWAYS);

        HBox center = new HBox(18, left, detail);
        center.setPadding(new Insets(4, 24, 18, 24));
        getContent().setCenter(center);
    }

    @Override
    public void onShow() {
        selected = null;
        rebuild();
    }

    private void rebuild() {
        List<OwnedDragon> dragons = getContext().getProfile().getDragons();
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
        infoLabel.setText("Dragons: " + getContext().getProfile().getDragons().size() + "  |  Coins: "
                + getContext().getProfile().getCoins());
    }

    private void onTileClicked(OwnedDragon dragon) {
        getContext().getSound().play(SoundPlayer.CLICK);
        selected = dragon;
        refreshState();
    }

    /** @return the scroll */
    public TileScroll getScroll() {
        return scroll;
    }

    /** @return the detail */
    public DragonDetailPane getDetail() {
        return detail;
    }

    /** @return the infoLabel */
    public Label getInfoLabel() {
        return infoLabel;
    }

    /** @return the tiles */
    public List<DragonTile> getTiles() {
        return tiles;
    }

    /** @return the selected */
    public OwnedDragon getSelected() {
        return selected;
    }

    /** @param selected the new selected */
    public void setSelected(OwnedDragon selected) {
        this.selected = selected;
    }
}

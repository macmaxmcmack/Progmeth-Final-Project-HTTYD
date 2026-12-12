package httyd.fx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import httyd.data.DragonRepository;
import httyd.model.dragon.DragonSpecies;
import httyd.model.field.BattlefieldType;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ImageFactoryTest {
    private static final DragonRepository REPO = DragonRepository.loadDefault();

    @BeforeAll
    static void toolkit() {
        FxTestSupport.start();
    }

    @Test
    void everySpeciesHasAPictureFile() {
        for (DragonSpecies species : REPO.all()) {
            Image img = SpriteFactory.dragon(species, 2);
            assertFalse(img.isError(), species.getId());
            assertEquals(SpriteFactory.W * 2, img.getWidth(), species.getId());
            assertEquals(SpriteFactory.H * 2, img.getHeight(), species.getId());
        }
    }

    @Test
    void scaleMultipliesTheSize() {
        DragonSpecies species = REPO.all().get(0);
        Image one = SpriteFactory.dragon(species, 1);
        Image three = SpriteFactory.dragon(species, 3);
        assertEquals(one.getWidth() * 3, three.getWidth());
        assertEquals(one.getHeight() * 3, three.getHeight());
    }

    @Test
    void picturesAreLoadedOnlyOnce() {
        DragonSpecies species = REPO.all().get(1);
        assertSame(SpriteFactory.dragon(species, 2), SpriteFactory.dragon(species, 2));
    }

    @Test
    void eggsAndBackdropsDrawWithoutErrors() {
        Canvas canvas = new Canvas(300, 200);
        for (int crack = 0; crack <= 3; crack++) {
            SpriteFactory.drawEgg(canvas.getGraphicsContext2D(), 10, 10, 2, crack);
        }
        for (BattlefieldType type : BattlefieldType.values()) {
            BackgroundFactory.draw(canvas.getGraphicsContext2D(), type, 0, 0, 300, 200);
        }
    }
}

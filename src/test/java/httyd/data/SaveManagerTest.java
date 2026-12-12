package httyd.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import httyd.model.dragon.OwnedDragon;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SaveManagerTest {
    private DragonRepository repo;
    private File dir;

    @BeforeEach
    void setUp() {
        repo = DragonRepository.loadDefault();
        dir = new File(System.getProperty("java.io.tmpdir"), "httyd-test-" + System.nanoTime());
    }

    private void write(File file, String text) throws IOException {
        file.getParentFile().mkdirs();
        FileWriter writer = new FileWriter(file);
        writer.write(text);
        writer.close();
    }

    @Test
    void saveThenLoadGivesTheSameProfile() throws IOException {
        Profile original = Profile.createNew(new GachaService(repo, new Random(11)));
        original.setCoins(777);
        original.setRecord(4, 2, 1);
        SaveManager manager = new SaveManager(new File(new File(dir, "nested"), "save.txt"), repo);
        manager.save(original);

        Profile loaded = manager.load();
        assertNotNull(loaded);
        assertEquals(777, loaded.getCoins());
        assertEquals(4, loaded.getWins());
        assertEquals(2, loaded.getLosses());
        assertEquals(1, loaded.getDraws());
        assertEquals(original.getNextId(), loaded.getNextId());
        assertEquals(original.getDragons().size(), loaded.getDragons().size());
        for (int i = 0; i < original.getDragons().size(); i++) {
            OwnedDragon a = original.getDragons().get(i);
            OwnedDragon b = loaded.getDragons().get(i);
            assertEquals(a.toSaveString(), b.toSaveString());
        }
    }

    @Test
    void missingFileGivesNull() {
        assertNull(new SaveManager(new File(dir, "none.txt"), repo).load());
    }

    @Test
    void corruptFileGivesNullInsteadOfCrashing() throws IOException {
        File file = new File(dir, "bad.txt");
        write(file, "coins=abc\ndragon=1,unknown,x\n");
        assertNull(new SaveManager(file, repo).load());
    }

    @Test
    void oldSaveWithExtraDragonFieldsStillLoads() throws IOException {
        // saves from the older version stored IV, nature, alpha and stars after the species id
        File file = new File(dir, "old.txt");
        write(file, "coins=120\nnext=3\nrecord=1,0,0\ndragon=1,toothless,2,-1,4,0,FIERCE,0,1\ndragon=2,skrill,0,0,0,0,CALM,1,2\n");
        Profile loaded = new SaveManager(file, repo).load();
        assertNotNull(loaded);
        assertEquals(2, loaded.getDragons().size());
        assertEquals("toothless", loaded.find(1).getSpecies().getId());
    }
}

package httyd.data;

import httyd.model.dragon.OwnedDragon;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * Saves and loads the {@link Profile} as a small text file. The file lives in the user's home
 * folder, so the game can run from any folder.
 */
public class SaveManager {
    private final File file;
    private final DragonRepository repository;

    /**
     * @param file       the save file
     * @param repository the species database used to restore dragons
     */
    public SaveManager(File file, DragonRepository repository) {
        this.file = file;
        this.repository = repository;
    }

    /**
     * @return the default save location {@code ~/.httyd-battle/save.txt}
     */
    public static File defaultFile() {
        return new File(System.getProperty("user.home") + File.separator + ".httyd-battle", "save.txt");
    }

    /**
     * Writes the profile.
     *
     * @param profile the profile
     * @throws IOException if the file cannot be written
     */
    public void save(Profile profile) throws IOException {
        file.getParentFile().mkdirs();
        FileWriter writer = new FileWriter(file);
        try {
            writer.write("coins=" + profile.getCoins() + "\n");
            writer.write("next=" + profile.getNextId() + "\n");
            writer.write("record=" + profile.getWins() + "," + profile.getLosses() + "," + profile.getDraws() + "\n");
            for (OwnedDragon d : profile.getDragons()) {
                writer.write("dragon=" + d.toSaveString() + "\n");
            }
        } finally {
            writer.close();
        }
    }

    /**
     * Reads the profile.
     *
     * @return the profile, or {@code null} if there is no usable save file
     */
    public Profile load() {
        if (!file.isFile()) {
            return null;
        }
        try {
            Scanner scanner = new Scanner(file);
            Profile profile = new Profile();
            try {
                while (scanner.hasNextLine()) {
                    readLine(profile, scanner.nextLine());
                }
            } finally {
                scanner.close();
            }
            if (profile.getDragons().isEmpty()) {
                return null;
            }
            return profile;
        } catch (FileNotFoundException e) {
            return null;
        } catch (RuntimeException e) {
            // a broken save file starts a new game instead of crashing
            return null;
        }
    }

    private void readLine(Profile profile, String line) {
        int eq = line.indexOf('=');
        if (eq < 0) {
            return;
        }
        String key = line.substring(0, eq);
        String value = line.substring(eq + 1);
        if (key.equals("coins")) {
            profile.setCoins(Integer.parseInt(value));
        } else if (key.equals("next")) {
            profile.setNextId(Integer.parseInt(value));
        } else if (key.equals("record")) {
            String[] r = value.split(",");
            profile.setRecord(Integer.parseInt(r[0]), Integer.parseInt(r[1]), Integer.parseInt(r[2]));
        } else if (key.equals("dragon")) {
            // older saves have more fields after the species id; they are ignored
            String[] p = value.split(",");
            profile.add(new OwnedDragon(Integer.parseInt(p[0]), repository.byId(p[1])));
        }
    }

    /** @return the file */
    public File getFile() {
        return file;
    }

    /** @return the repository */
    public DragonRepository getRepository() {
        return repository;
    }
}

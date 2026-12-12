package httyd.fx;

import java.net.URL;
import javafx.scene.media.AudioClip;

/**
 * Plays the sound effects and the background music from the WAV files in
 * {@code src/main/resources/sounds/}. If a file is missing or the computer has no sound device,
 * the game simply stays silent.
 */
public class SoundPlayer {
    private static final double EFFECT_VOLUME = 0.9;
    private static final double MUSIC_VOLUME = 0.35;

    // the sound effects; each number is a position in FILES
    /** Button click. */
    public static final int CLICK = 0;
    /** An attack hits. */
    public static final int HIT = 1;
    /** A critical hit. */
    public static final int CRIT = 2;
    /** An attack is dodged. */
    public static final int DODGE = 3;
    /** HP is healed. */
    public static final int HEAL = 4;
    /** A dragon faints. */
    public static final int FAINT = 5;
    /** The player wins. */
    public static final int WIN = 6;
    /** The player loses. */
    public static final int LOSE = 7;
    /** An egg cracks. */
    public static final int EGG_CRACK = 8;
    /** An egg opens. */
    public static final int EGG_OPEN = 9;
    /** An ultimate move. */
    public static final int ULTIMATE = 10;
    /** A status effect. */
    public static final int STATUS = 11;

    /** File names in {@code sounds/}, in the same order as the numbers above. */
    private static final String[] FILES = {"click", "hit", "crit", "dodge", "heal", "faint", "win", "lose",
        "egg_crack", "egg_open", "ultimate", "status"};

    /** One clip per sound number; null if that file could not be loaded. */
    private final AudioClip[] effects = new AudioClip[FILES.length];
    private AudioClip music;
    private boolean musicPlaying;
    private boolean muted;

    /** Creates the player and loads all sounds. */
    public SoundPlayer() {
        for (int i = 0; i < FILES.length; i++) {
            effects[i] = load(FILES[i]);
        }
        music = load("music");
        if (music != null) {
            music.setCycleCount(AudioClip.INDEFINITE);
        }
    }

    /** @return the clip of a sound file, or {@code null} if it cannot be loaded */
    private static AudioClip load(String name) {
        URL url = ClassLoader.getSystemResource("sounds/" + name + ".wav");
        if (url == null) {
            return null;
        }
        try {
            return new AudioClip(url.toString());
        } catch (RuntimeException e) {
            // no sound device or the file cannot be read: play nothing
            return null;
        }
    }

    /** @return true if sound is switched off */
    public boolean isMuted() {
        return muted;
    }

    /**
     * Switches sound on or off.
     *
     * @param muted true to silence everything
     */
    public void setMuted(boolean muted) {
        this.muted = muted;
        if (muted) {
            stopMusic();
        }
    }

    /**
     * Plays a sound effect once.
     *
     * @param sound one of the sound numbers, for example {@link #CLICK}
     */
    public void play(int sound) {
        AudioClip clip = effects[sound];
        if (!muted && clip != null) {
            clip.play(EFFECT_VOLUME);
        }
    }

    /** Starts the looping background music. */
    public void startMusic() {
        if (!muted && music != null && !musicPlaying) {
            music.play(MUSIC_VOLUME);
            musicPlaying = true;
        }
    }

    /** Stops the background music. */
    public void stopMusic() {
        if (music != null) {
            music.stop();
        }
        musicPlaying = false;
    }

    /** @return the effects */
    public AudioClip[] getEffects() {
        return effects;
    }

    /** @return the music */
    public AudioClip getMusic() {
        return music;
    }

    /** @param music the new music */
    public void setMusic(AudioClip music) {
        this.music = music;
    }

    /** @return the musicPlaying */
    public boolean isMusicPlaying() {
        return musicPlaying;
    }

    /** @param musicPlaying the new musicPlaying */
    public void setMusicPlaying(boolean musicPlaying) {
        this.musicPlaying = musicPlaying;
    }
}

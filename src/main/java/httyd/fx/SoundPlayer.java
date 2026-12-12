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

    /** The sound effects. Each one is played from {@code sounds/<name in lower case>.wav}. */
    public enum Sound {
        CLICK, HIT, CRIT, DODGE, HEAL, FAINT, WIN, LOSE, EGG_CRACK, EGG_OPEN, ULTIMATE, STATUS
    }

    /** One clip per {@link Sound} (index = ordinal()); null if that file could not be loaded. */
    private final AudioClip[] effects = new AudioClip[Sound.values().length];
    private AudioClip music;
    private boolean musicPlaying;
    private boolean muted;

    /** Creates the player and loads all sounds. */
    public SoundPlayer() {
        for (Sound s : Sound.values()) {
            effects[s.ordinal()] = load(s.name().toLowerCase());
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
     * @param sound the effect
     */
    public void play(Sound sound) {
        AudioClip clip = effects[sound.ordinal()];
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
}

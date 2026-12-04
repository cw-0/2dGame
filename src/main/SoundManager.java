package main;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;
import java.util.Random;

public class SoundManager {
    private Clip[] hitSounds = new Clip[8];
    private Clip[] missSounds = new Clip[3];
    private Clip sink;
    private Clip gameover;

    private Random random = new Random();

    public SoundManager() {
        for (int i = 0; i < hitSounds.length; i++) {
            hitSounds[i] = loadSound(
                    "assets/sounds/hit" + (i + 1) + ".wav");
        }

        for (int i = 0; i < missSounds.length; i++) {
            missSounds[i] = loadSound(
                    "assets/sounds/miss" + (i + 1) + ".wav");
        }

        sink = loadSound("assets/sounds/sink.wav");
        gameover = loadSound("assets/sounds/gameover.wav");
    }

    private Clip loadSound(String path) {
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(path));
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            return clip;
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println("Could not load sound: " + path);
            return null;
        }
    }

    private void play(Clip clip) {
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public void playHit() {
        int index = random.nextInt(hitSounds.length);
        play(hitSounds[index]);
    }

    public void playMiss() {
        int index = random.nextInt(missSounds.length);
        play(missSounds[index]);
    }

    public void playSink() {
        play(sink);
    }

    public void playGameOver() {
        play(gameover);
    }
} // END SOUND MANAGER

package com.alarmclock.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/**
 * Utility class to play and stop custom wav files using the Java Sound API (javax.sound.sampled).
 */
public class SoundPlayer {
    private Clip clip;

    /**
     * Plays a WAV file from the specified path in a continuous loop.
     * Starts in a background thread implicitly managed by the Java Sound API.
     *
     * @param filePath the absolute path to the wav file
     */
    public synchronized void play(String filePath) {
        // Stop any current playing sound before playing a new one
        stop();

        if (filePath == null || filePath.trim().isEmpty()) {
            System.err.println("SoundPlayer Error: File path is empty or null.");
            return;
        }

        File soundFile = new File(filePath);
        if (!soundFile.exists() || !soundFile.isFile()) {
            System.err.println("SoundPlayer Error: File does not exist at path: " + filePath);
            return;
        }

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            
            // Get a clip resource
            clip = AudioSystem.getClip();
            
            // Open the audio stream in the clip
            clip.open(audioStream);
            
            // Loop continuously for alarm behavior
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            
            // Start playing
            clip.start();
        } catch (UnsupportedAudioFileException e) {
            System.err.println("SoundPlayer Error: Audio file format not supported. Please select a valid PCM .wav file. " + e.getMessage());
        } catch (IOException e) {
            System.err.println("SoundPlayer Error: I/O error reading audio file. " + e.getMessage());
        } catch (LineUnavailableException e) {
            System.err.println("SoundPlayer Error: Audio line unavailable. " + e.getMessage());
        } catch (Exception e) {
            System.err.println("SoundPlayer Error: An unexpected error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Stops the playing audio clip and releases its resources.
     */
    public synchronized void stop() {
        try {
            if (clip != null) {
                if (clip.isRunning()) {
                    clip.stop();
                }
                clip.close();
                clip = null;
            }
        } catch (Exception e) {
            System.err.println("SoundPlayer Error: Failed to stop playback: " + e.getMessage());
        }
    }
}

package com.yourcompany.huffman.service;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaException;
import javafx.util.Duration;

import java.io.File;
import java.nio.file.Paths;

/**
 * Service for playing background music in the application.
 */
public class MusicService {
    
    private MediaPlayer mediaPlayer;
    private boolean isPlaying = false;
    private boolean isLooping = true;
    private double volume = 0.5; // Default volume level (0.0 to 1.0)
    private boolean hasError = false;
    
    /**
     * Loads a music file and prepares it for playback.
     * 
     * @param musicFilePath Path to the music file
     * @return True if loaded successfully, false otherwise
     */
    public boolean loadMusic(String musicFilePath) {
        try {
            hasError = false;
            File musicFile = new File(musicFilePath);
            if (!musicFile.exists()) {
                System.err.println("Music file not found: " + musicFilePath);
                hasError = true;
                return false;
            }
            
            System.out.println("Loading music file: " + musicFilePath);
            System.out.println("File size: " + musicFile.length() + " bytes");
            
            // Skip files that are too small to be valid MP3s
            if (musicFile.length() < 10000) {
                System.err.println("File is too small to be a valid MP3: " + musicFilePath);
                hasError = true;
                return false;
            }
            
            // Create media and player
            Media media = new Media(musicFile.toURI().toString());
            if (mediaPlayer != null) {
                mediaPlayer.dispose(); // Clean up previous player if exists
            }
            
            mediaPlayer = new MediaPlayer(media);
            mediaPlayer.setVolume(volume);
            
            // Add error listener
            mediaPlayer.setOnError(() -> {
                hasError = true;
                if (mediaPlayer.getError() != null) {
                    System.err.println("Media error: " + mediaPlayer.getError().getMessage());
                } else {
                    System.err.println("Unknown media error occurred");
                }
            });
            
            // Add ready listener
            mediaPlayer.setOnReady(() -> {
                System.out.println("Media ready: " + media.getDuration().toSeconds() + " seconds");
            });
            
            // Set to loop by default
            if (isLooping) {
                mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            }
            
            // Add end of media listener
            mediaPlayer.setOnEndOfMedia(() -> {
                System.out.println("End of media reached");
                if (!isLooping) {
                    isPlaying = false;
                }
            });
            
            // Auto-play if it was already playing
            if (isPlaying) {
                mediaPlayer.play();
                System.out.println("Auto-playing from loadMusic");
            }
            
            return true;
        } catch (MediaException e) {
            System.err.println("Media exception loading music: " + e.getMessage());
            e.printStackTrace();
            hasError = true;
            return false;
        } catch (Exception e) {
            System.err.println("Error loading music: " + e.getMessage());
            e.printStackTrace();
            hasError = true;
            return false;
        }
    }
    
    /**
     * Starts or resumes playback of the music.
     */
    public void play() {
        if (mediaPlayer != null && !hasError) {
            System.out.println("Starting music playback");
            mediaPlayer.play();
            isPlaying = true;
        } else {
            System.err.println("Cannot play music: mediaPlayer is null or has error");
        }
    }
    
    /**
     * Pauses the music playback.
     */
    public void pause() {
        if (mediaPlayer != null && !hasError) {
            mediaPlayer.pause();
            isPlaying = false;
        }
    }
    
    /**
     * Stops the music playback and resets to beginning.
     */
    public void stop() {
        if (mediaPlayer != null && !hasError) {
            mediaPlayer.stop();
            isPlaying = false;
        }
    }
    
    /**
     * Toggles between play and pause states.
     * 
     * @return The new play state (true if playing, false if paused)
     */
    public boolean togglePlayPause() {
        if (mediaPlayer != null && !hasError) {
            if (isPlaying) {
                pause();
            } else {
                play();
            }
        }
        return isPlaying;
    }
    
    /**
     * Sets the volume level (0.0 to 1.0).
     * 
     * @param volume The volume level, clamped between 0.0 and 1.0
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume)); // Clamp between 0.0 and 1.0
        if (mediaPlayer != null) {
            mediaPlayer.setVolume(this.volume);
        }
    }
    
    /**
     * Gets the current volume level.
     * 
     * @return The current volume level (0.0 to 1.0)
     */
    public double getVolume() {
        return volume;
    }
    
    /**
     * Sets whether the music should loop.
     * 
     * @param loop True to enable looping, false to disable
     */
    public void setLooping(boolean loop) {
        this.isLooping = loop;
        if (mediaPlayer != null) {
            mediaPlayer.setCycleCount(loop ? MediaPlayer.INDEFINITE : 1);
        }
    }
    
    /**
     * Checks if the music is currently playing.
     * 
     * @return True if playing, false if paused or stopped
     */
    public boolean isPlaying() {
        return isPlaying && !hasError;
    }
    
    /**
     * Checks if the current media has an error.
     * 
     * @return True if there's an error, false otherwise
     */
    public boolean hasError() {
        return hasError;
    }
    
    /**
     * Seeks to a specific position in the music.
     * 
     * @param seconds The position in seconds
     */
    public void seekTo(double seconds) {
        if (mediaPlayer != null && !hasError) {
            mediaPlayer.seek(Duration.seconds(seconds));
        }
    }
    
    /**
     * Gets the total duration of the music in seconds.
     * 
     * @return The duration in seconds, or 0 if no music is loaded
     */
    public double getDuration() {
        return (mediaPlayer != null && !hasError && mediaPlayer.getTotalDuration() != null) 
                ? mediaPlayer.getTotalDuration().toSeconds() 
                : 0.0;
    }
    
    /**
     * Gets the current position in the music in seconds.
     * 
     * @return The current position in seconds, or 0 if no music is loaded
     */
    public double getCurrentPosition() {
        return (mediaPlayer != null && !hasError && mediaPlayer.getCurrentTime() != null) 
                ? mediaPlayer.getCurrentTime().toSeconds() 
                : 0.0;
    }
    
    /**
     * Cleans up resources used by the music player.
     * Should be called when closing the application.
     */
    public void dispose() {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }
} 
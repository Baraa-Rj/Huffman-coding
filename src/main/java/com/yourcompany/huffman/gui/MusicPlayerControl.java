package com.yourcompany.huffman.gui;

import com.yourcompany.huffman.service.MusicService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * UI component for music player controls.
 */
public class MusicPlayerControl extends VBox {

    private final MusicService musicService;
    private final Label songNameLabel;
    private final Button playPauseButton;
    private final Button prevButton;
    private final Button nextButton;
    private final Slider volumeSlider;
    private final Slider positionSlider;
    private final Label timeLabel;
    private final ScheduledExecutorService scheduler;
    private boolean trackingActive = false;
    
    // Current playlist
    private List<File> playlist = new ArrayList<>();
    private int currentSongIndex = -1;

    // Colors
    private final Color accentColor = Color.web("#1ce783"); // Bright green

    /**
     * Creates a new music player control.
     */
    public MusicPlayerControl() {
        super(5); // 5px spacing between children
        setPadding(new Insets(5));
        setStyle("-fx-background-color: linear-gradient(to bottom, #2a2a2a, #1a1a1a); -fx-border-color: #1ce783; -fx-border-width: 2px; -fx-border-radius: 5px;");
        setMaxSize(240, 120);
        
        // Initialize music service
        musicService = new MusicService();
        
        // Create UI components
        songNameLabel = new Label("Music Player");
        songNameLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        songNameLabel.setStyle("-fx-text-fill: #1ce783;");
        songNameLabel.setTextAlignment(TextAlignment.CENTER);
        songNameLabel.setMaxWidth(Double.MAX_VALUE);
        songNameLabel.setAlignment(Pos.CENTER);
        
        // Create player buttons
        playPauseButton = new Button();
        createPlayButton();
        playPauseButton.setOnAction(e -> togglePlayPause());
        
        // Create previous and next buttons
        prevButton = new Button();
        createPrevButton();
        prevButton.setOnAction(e -> playPreviousSong());
        
        nextButton = new Button();
        createNextButton();
        nextButton.setOnAction(e -> playNextSong());
        
        // Create volume control
        volumeSlider = new Slider(0, 100, 70);
        volumeSlider.setPrefWidth(80);
        volumeSlider.setStyle("-fx-control-inner-background: #555555; -fx-accent: #1ce783;");
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> 
            musicService.setVolume(newVal.doubleValue() / 100));
        
        // Create position slider
        positionSlider = new Slider(0, 1, 0);
        positionSlider.setDisable(true);
        positionSlider.setPrefWidth(150);
        positionSlider.setStyle("-fx-control-inner-background: #555555; -fx-accent: #1ce783;");
        positionSlider.setOnMousePressed(e -> trackingActive = true);
        positionSlider.setOnMouseReleased(e -> {
            if (musicService.isPlaying()) {
                musicService.seekTo(positionSlider.getValue());
            }
            trackingActive = false;
        });
        
        // Create time label
        timeLabel = new Label("0:00");
        timeLabel.setStyle("-fx-text-fill: #1ce783;");
        timeLabel.setMinWidth(35);
        
        // Create layout - more compact
        HBox buttonBox = new HBox(5, prevButton, playPauseButton, nextButton);
        buttonBox.setAlignment(Pos.CENTER);
        
        HBox controlBox = new HBox(5, buttonBox, volumeSlider);
        controlBox.setAlignment(Pos.CENTER);
        HBox.setHgrow(volumeSlider, Priority.ALWAYS);
        
        HBox progressBox = new HBox(5, positionSlider, timeLabel);
        progressBox.setAlignment(Pos.CENTER);
        
        // Add components to the layout
        getChildren().addAll(songNameLabel, controlBox, progressBox);
        
        // Initialize periodic updater for slider and time label
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::updateTimeInfo, 0, 500, TimeUnit.MILLISECONDS);
        
        // Initial state
        updateButtonStates();
    }
    
    /**
     * Creates a play button with a triangle icon
     */
    private void createPlayButton() {
        // Create a green triangle (play icon)
        Polygon playIcon = new Polygon();
        playIcon.getPoints().addAll(
            0.0, 0.0,
            0.0, 16.0,
            14.0, 8.0
        );
        playIcon.setFill(accentColor);
        
        // Style the button
        playPauseButton.setGraphic(playIcon);
        playPauseButton.setText("");
        playPauseButton.setStyle("-fx-background-color: #333333; -fx-padding: 8px;");
        playPauseButton.setPrefSize(36, 36);
        playPauseButton.setMinSize(36, 36);
        playPauseButton.setTooltip(new Tooltip("Play/Pause"));
    }
    
    /**
     * Creates a pause button with two rectangles as icon
     */
    private void createPauseButton() {
        // Create a pause icon (two vertical rectangles)
        HBox pauseIcon = new HBox(4);
        pauseIcon.setAlignment(Pos.CENTER);
        
        Rectangle rect1 = new Rectangle(5, 16);
        rect1.setFill(accentColor);
        
        Rectangle rect2 = new Rectangle(5, 16);
        rect2.setFill(accentColor);
        
        pauseIcon.getChildren().addAll(rect1, rect2);
        
        // Style the button
        playPauseButton.setGraphic(pauseIcon);
        playPauseButton.setText("");
        playPauseButton.setStyle("-fx-background-color: #333333; -fx-padding: 8px;");
    }
    
    /**
     * Creates a previous button with a triangle icon pointing left
     */
    private void createPrevButton() {
        // Create a left-pointing triangle
        Polygon prevIcon = new Polygon();
        prevIcon.getPoints().addAll(
            12.0, 0.0,
            12.0, 16.0,
            0.0, 8.0
        );
        prevIcon.setFill(accentColor);
        
        // Style the button
        prevButton.setGraphic(prevIcon);
        prevButton.setText("");
        prevButton.setStyle("-fx-background-color: #333333; -fx-padding: 6px;");
        prevButton.setPrefSize(28, 28);
        prevButton.setMinSize(28, 28);
        prevButton.setTooltip(new Tooltip("Previous song"));
    }
    
    /**
     * Creates a next button with a triangle icon pointing right
     */
    private void createNextButton() {
        // Create a right-pointing triangle
        Polygon nextIcon = new Polygon();
        nextIcon.getPoints().addAll(
            0.0, 0.0,
            0.0, 16.0,
            12.0, 8.0
        );
        nextIcon.setFill(accentColor);
        
        // Style the button
        nextButton.setGraphic(nextIcon);
        nextButton.setText("");
        nextButton.setStyle("-fx-background-color: #333333; -fx-padding: 6px;");
        nextButton.setPrefSize(28, 28);
        nextButton.setMinSize(28, 28);
        nextButton.setTooltip(new Tooltip("Next song"));
    }
    
    /**
     * Updates button states based on playlist position
     */
    private void updateButtonStates() {
        prevButton.setDisable(currentSongIndex <= 0 || playlist.isEmpty());
        nextButton.setDisable(currentSongIndex >= playlist.size() - 1 || playlist.isEmpty());
    }
    
    /**
     * Loads a music file.
     * 
     * @param filePath Path to the music file
     * @return True if loaded successfully, false otherwise
     */
    public boolean loadMusic(String filePath) {
        // First add the song to the playlist
        File songFile = new File(filePath);
        if (!songFile.exists()) {
            System.err.println("Music file not found: " + filePath);
            return false;
        }
        
        // Start a new playlist with this song
        playlist.clear();
        playlist.add(songFile);
        currentSongIndex = 0;
        
        // Then load and play it
        return loadCurrentSong();
    }
    
    /**
     * Loads the music files in the specified directory.
     * 
     * @param directoryPath Path to the directory containing music files
     * @return True if at least one song was loaded successfully
     */
    public boolean loadMusicDirectory(String directoryPath) {
        File dir = new File(directoryPath);
        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("Music directory not found: " + directoryPath);
            return false;
        }
        
        // Find all MP3 files
        File[] musicFiles = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".mp3"));
        if (musicFiles == null || musicFiles.length == 0) {
            System.err.println("No MP3 files found in directory: " + directoryPath);
            return false;
        }
        
        // Set the playlist
        playlist.clear();
        playlist.addAll(Arrays.asList(musicFiles));
        
        // Start with the first song
        currentSongIndex = 0;
        updateButtonStates();
        
        // Load and play the first song
        return loadCurrentSong();
    }
    
    /**
     * Loads and plays the current song in the playlist
     */
    private boolean loadCurrentSong() {
        if (currentSongIndex < 0 || currentSongIndex >= playlist.size()) {
            return false;
        }
        
        File songFile = playlist.get(currentSongIndex);
        try {
            boolean success = musicService.loadMusic(songFile.getAbsolutePath());
            
            if (success) {
                // Update UI with song info
                String songName = songFile.getName();
                // Truncate if too long
                if (songName.length() > 25) {
                    songName = songName.substring(0, 22) + "...";
                }
                songNameLabel.setText(songName);
                
                // Reset position slider
                positionSlider.setDisable(false);
                positionSlider.setMax(musicService.getDuration());
                updateTimeInfo();
                
                // Start playing
                musicService.play();
                updatePlayPauseButton(true);
                System.out.println("Started playing music: " + songFile.getName());
                
                // Update button states
                updateButtonStates();
                return true;
            } else {
                System.err.println("Failed to load music: " + songFile.getAbsolutePath());
                handleMediaError(songFile);
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error playing file: " + e.getMessage());
            e.printStackTrace();
            handleMediaError(songFile);
            return false;
        }
    }
    
    /**
     * Handles media errors by trying to play the next song
     */
    private void handleMediaError(File failedFile) {
        System.err.println("Could not play file: " + failedFile.getName() + " - Trying next song");
        songNameLabel.setText("Error: " + failedFile.getName());
        
        // Try the next song after a short delay
        java.util.Timer timer = new java.util.Timer();
        timer.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    // Skip to next song if available, otherwise go to the first song
                    if (currentSongIndex < playlist.size() - 1) {
                        playNextSong();
                    } else if (!playlist.isEmpty()) {
                        currentSongIndex = 0;
                        loadCurrentSong();
                    }
                });
            }
        }, 2000); // 2 second delay
    }
    
    /**
     * Plays the next song in the playlist
     */
    public void playNextSong() {
        if (currentSongIndex < playlist.size() - 1) {
            currentSongIndex++;
            loadCurrentSong();
        }
    }
    
    /**
     * Plays the previous song in the playlist
     */
    public void playPreviousSong() {
        if (currentSongIndex > 0) {
            currentSongIndex--;
            loadCurrentSong();
        }
    }
    
    /**
     * Toggles between play and pause states.
     */
    private void togglePlayPause() {
        boolean isPlaying = musicService.togglePlayPause();
        updatePlayPauseButton(isPlaying);
    }
    
    /**
     * Updates the play/pause button appearance based on play state.
     * 
     * @param isPlaying Whether music is currently playing
     */
    private void updatePlayPauseButton(boolean isPlaying) {
        if (isPlaying) {
            createPauseButton();
        } else {
            createPlayButton();
        }
        System.out.println("Player state updated: " + (isPlaying ? "PLAYING" : "PAUSED"));
    }
    
    /**
     * Updates the position slider and time label.
     */
    private void updateTimeInfo() {
        if (musicService.isPlaying() && !trackingActive) {
            double currentPos = musicService.getCurrentPosition();
            double duration = musicService.getDuration();
            
            javafx.application.Platform.runLater(() -> {
                positionSlider.setValue(currentPos);
                timeLabel.setText(formatTime(currentPos));
                
                // Auto-advance to next song when current song ends
                if (Math.abs(currentPos - duration) < 0.5 && duration > 0) {
                    playNextSong();
                }
            });
        }
    }
    
    /**
     * Formats time in seconds to a mm:ss string.
     * 
     * @param seconds Time in seconds
     * @return Formatted time string
     */
    private String formatTime(double seconds) {
        int mins = (int) (seconds / 60);
        int secs = (int) (seconds % 60);
        return String.format("%d:%02d", mins, secs);
    }
    
    /**
     * Stops the music and cleans up resources.
     * Should be called when closing the application.
     */
    public void dispose() {
        scheduler.shutdown();
        musicService.dispose();
    }
} 
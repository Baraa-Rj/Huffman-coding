package com.yourcompany.huffman.gui;

import com.yourcompany.huffman.core.HuffmanNode;
import com.yourcompany.huffman.model.CodeEntry;
import com.yourcompany.huffman.model.CompressionResult;
import com.yourcompany.huffman.model.DecompressionResult;
import com.yourcompany.huffman.model.HeaderEntry;
import com.yourcompany.huffman.model.HeaderInfo;
import com.yourcompany.huffman.service.CompressionService;
import com.yourcompany.huffman.util.FileUtils;
import com.yourcompany.huffman.util.LogUtils;
import com.yourcompany.huffman.util.PerformanceUtils;
import com.yourcompany.huffman.util.StringUtils;
import com.yourcompany.huffman.util.CompressionAnalyzer;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

// Layout imports
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// Animation imports
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.util.Duration;

// Chart import
import javafx.scene.chart.PieChart;

// Alert import
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

// Concurrency imports
import javafx.concurrent.Task;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainController {

    @FXML private StackPane rootStackPane;
    @FXML private VBox welcomePane;
    @FXML private Button startButton;
    @FXML private TabPane mainTabPane;

    @FXML private Button compressButton;
    @FXML private Button decompressButton;
    @FXML private Label statusLabel;

    // TableViews and Columns
    @FXML private TableView<CodeEntry> codesTable;
    @FXML private TableColumn<CodeEntry, String> charColumn;
    @FXML private TableColumn<CodeEntry, String> codeColumn;

    @FXML private TableView<HeaderEntry> headerTable;
    @FXML private TableColumn<HeaderEntry, String> fieldColumn;
    @FXML private TableColumn<HeaderEntry, String> valueColumn;

    // Compression Tab Stats Components
    @FXML private TextArea compressStatsTextArea;
    @FXML private PieChart compressPieChart;

    // Decompression Tab Components
    @FXML private TextArea decompressStatsTextArea;
    @FXML private PieChart decompressPieChart;

    // Progress Bars
    @FXML private ProgressBar compressProgressBar;
    @FXML private ProgressBar decompressProgressBar;

    // Service for compression/decompression operations
    private final CompressionService compressionService = new CompressionService();
    private final FileChooser fileChooser = new FileChooser();

    // Music player
    private MusicPlayerControl musicPlayer;
    @FXML private VBox musicPlayerContainer;

    @FXML
    private void initialize() {
        // Initialize logging
        LogUtils.initialize();
        LogUtils.info("Application started");
        
        // Setup TableView columns
        charColumn.setCellValueFactory(new PropertyValueFactory<>("character"));
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));

        fieldColumn.setCellValueFactory(new PropertyValueFactory<>("field"));
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));

        // Clear tables, stats areas, charts initially
        codesTable.setItems(FXCollections.observableArrayList());
        headerTable.setItems(FXCollections.observableArrayList());
        compressStatsTextArea.clear();
        compressPieChart.setData(FXCollections.observableArrayList());
        decompressStatsTextArea.clear();
        decompressPieChart.setData(FXCollections.observableArrayList());

        // Hide progress bars initially
        compressProgressBar.setVisible(false);
        decompressProgressBar.setVisible(false);

        // Set Placeholders
        codesTable.setPlaceholder(new Label("Compress a file to see Huffman codes"));
        headerTable.setPlaceholder(new Label("Compress a file to see header details"));
        compressPieChart.setTitle("Original vs Compressed Size"); // Set title
        decompressPieChart.setTitle("Compressed File Breakdown"); // Keep title

        // Make TabPane invisible initially
        mainTabPane.setVisible(false);
        mainTabPane.setOpacity(0.0); // Start transparent for fade-in

        // Initialize music player
        initializeMusicPlayer();

        // Tab Change Animation Listener (keep this)
        mainTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() != null) {
                Node content = newTab.getContent();
                content.setOpacity(0.0);
                FadeTransition ft = new FadeTransition(Duration.millis(350), content);
                ft.setFromValue(0.0);
                ft.setToValue(1.0);
                ft.play();
            }
        });
        
        LogUtils.debug("UI initialized successfully");
    }

    /**
     * Initializes the music player and loads the theme song.
     */
    private void initializeMusicPlayer() {
        musicPlayer = new MusicPlayerControl();
        
        if (musicPlayerContainer != null) {
            musicPlayerContainer.getChildren().add(musicPlayer);
            LogUtils.info("Music player added to container");
        } else {
            LogUtils.error("musicPlayerContainer is null, cannot add music player");
            
            // Fallback: Add the music player directly to the root if container is not available
            if (rootStackPane != null) {
                // Create a container for the music player and position it in the bottom right
                VBox playerContainer = new VBox();
                playerContainer.setMaxWidth(240);
                playerContainer.setMaxHeight(140);
                StackPane.setAlignment(playerContainer, javafx.geometry.Pos.BOTTOM_RIGHT);
                playerContainer.setPadding(new javafx.geometry.Insets(5, 10, 10, 10));
                
                // Add the music player to the fallback container
                playerContainer.getChildren().add(musicPlayer);
                
                // Add the container to the root StackPane
                rootStackPane.getChildren().add(playerContainer);
                LogUtils.info("Music player added to rootStackPane (fallback)");
            }
        }
        
        // Create and check music directory
        File musicDir = new File("music");
        if (!musicDir.exists()) {
            LogUtils.info("Creating music directory");
            boolean created = musicDir.mkdir();
            if (!created) {
                LogUtils.error("Failed to create music directory");
            }
        }
        
        // Load all songs from the music directory
        if (musicDir.exists() && musicDir.isDirectory()) {
            boolean loaded = musicPlayer.loadMusicDirectory("music");
            if (loaded) {
                LogUtils.info("Music directory loaded successfully");
            } else {
                LogUtils.error("Failed to load music directory");
                LogUtils.info("Showing music player without music");
            }
        } else {
            LogUtils.error("Music directory not found or not a directory");
            LogUtils.info("Showing music player without music");
        }
    }

    @FXML
    private void handleStart() {
        LogUtils.info("User clicked Start button");
        
        // Fade out Welcome Pane
        FadeTransition ftWelcome = new FadeTransition(Duration.millis(400), welcomePane);
        ftWelcome.setFromValue(1.0);
        ftWelcome.setToValue(0.0);
        ftWelcome.setOnFinished(event -> {
            welcomePane.setVisible(false); // Hide after fade

            // Make TabPane visible and fade it in
            mainTabPane.setVisible(true);
            FadeTransition ftTabs = new FadeTransition(Duration.millis(500), mainTabPane);
            ftTabs.setFromValue(0.0);
            ftTabs.setToValue(1.0);
            ftTabs.play();

            // Ensure first tab content is visible after fade (if needed)
            Tab selectedTab = mainTabPane.getSelectionModel().getSelectedItem();
            if (selectedTab != null && selectedTab.getContent() != null) {
                selectedTab.getContent().setOpacity(1.0); // It should already be handled by listener, but safe fallback
            }
            updateStatus("Ready. Select an action."); // Set status now
        });
        ftWelcome.play();
    }

    @FXML
    private void handleCompress() {
        Stage stage = (Stage) compressButton.getScene().getWindow();
        fileChooser.setTitle("Select File to Compress");
        File inputFile = fileChooser.showOpenDialog(stage);

        if (inputFile != null) {
            String inputPath = inputFile.getAbsolutePath();
            String compressedPath = FileUtils.getOutputPath(inputPath, ".huff");
            
            LogUtils.info("Starting compression for: " + inputPath);

            // Reset UI components for new operation
            updateStatus("Starting compression for " + inputFile.getName() + "...");
            codesTable.getItems().clear();
            headerTable.getItems().clear();
            compressStatsTextArea.clear();
            compressPieChart.setData(FXCollections.observableArrayList());
            compressProgressBar.progressProperty().unbind();
            compressProgressBar.setProgress(0.0);
            compressProgressBar.setVisible(true);
            compressButton.setDisable(true);
            decompressButton.setDisable(true);

            // Create and run the background task
            Task<CompressionResult> compressTask = new Task<CompressionResult>() {
                @Override
                protected CompressionResult call() throws Exception {
                    try {
                        // Use the compression service to perform the operation
                        return compressionService.compressFile(
                            inputPath, 
                            compressedPath,
                            // Progress callback - fix parameter incompatibility with lambda
                            progress -> updateProgress(progress, 1.0),
                            // Status callback - fix parameter incompatibility with lambda
                            message -> updateMessage(message)
                        );
                    } catch (IOException e) {
                        LogUtils.error("Compression failed", e);
                        updateMessage("Error during compression!");
                        throw e;
                    }
                }
            };

            // Bind progress bar to task progress
            compressProgressBar.progressProperty().bind(compressTask.progressProperty());

            // Update status label based on task message
            compressTask.messageProperty().addListener((obs, oldMsg, newMsg) -> updateStatus(newMsg));

            // Handle successful completion
            compressTask.setOnSucceeded(event -> {
                CompressionResult result = compressTask.getValue();
                
                // Update UI with results
                displayCodes(result.getFrequencyMap());
                displayHeaderInfo(result.getHeaderInfo());
                updateCompressStatsArea(result.getStatsMessage());
                updateCompressPieChart(result.getOriginalSize(), result.getCompressedSize());
                
                double savingsPercent = PerformanceUtils.calculateSpaceSaving(
                    result.getOriginalSize(), result.getCompressedSize());
                    
                String successMessage = String.format(
                    "File compressed successfully.\nSize reduced by %.2f%%\nFrom: %s\nTo: %s",
                    savingsPercent,
                    FileUtils.formatFileSize(result.getOriginalSize()),
                    FileUtils.formatFileSize(result.getCompressedSize()));
                
                LogUtils.info("Compression successful: " + result.getInputFileName());
                
                showCompletionDialog("Compression Successful", successMessage, AlertType.INFORMATION);
                
                // Generate and display detailed compression report
                String detailedReport = CompressionAnalyzer.generateCompressionReport(result);
                updateCompressStatsArea(detailedReport);
                
                compressProgressBar.setVisible(false);
                compressButton.setDisable(false);
                decompressButton.setDisable(false);
            });

            // Handle failure
            compressTask.setOnFailed(event -> {
                Throwable ex = compressTask.getException();
                updateStatus("Compression Error!");
                String errorMsg = (ex != null) ? ex.getMessage() : "Unknown error";
                showCompletionDialog("Compression Error", "Failed to compress file: " + errorMsg, AlertType.ERROR);
                System.err.println("Compression Task Failed:");
                if (ex != null) {
                    ex.printStackTrace();
                    LogUtils.error("Compression task failed", ex);
                }
                compressProgressBar.setVisible(false);
                compressButton.setDisable(false);
                decompressButton.setDisable(false);
            });

            // Start the task on a background thread
            new Thread(compressTask).start();
        }
    }

    @FXML
    private void handleDecompress() {
        Stage stage = (Stage) decompressButton.getScene().getWindow();
        fileChooser.setTitle("Select File to Decompress (.huff)");
        fileChooser.getExtensionFilters().setAll(new FileChooser.ExtensionFilter("Huffman Compressed Files", "*.huff"));
        File inputFile = fileChooser.showOpenDialog(stage);
        fileChooser.getExtensionFilters().clear();

        if (inputFile != null) {
            String inputPath = inputFile.getAbsolutePath();
            // Use a better naming strategy for decompressed files
            String outputPath = generateDecompressedFilename(inputPath);
            
            LogUtils.info("Starting decompression for: " + inputPath);

            // Reset UI
            updateStatus("Starting decompression for " + inputFile.getName() + "...");
            codesTable.getItems().clear();
            headerTable.getItems().clear();
            headerTable.setPlaceholder(new Label("Header info not shown during decompression"));
            decompressStatsTextArea.clear();
            decompressPieChart.setData(FXCollections.observableArrayList());
            decompressProgressBar.progressProperty().unbind();
            decompressProgressBar.setProgress(0.0);
            decompressProgressBar.setVisible(true);
            compressButton.setDisable(true);
            decompressButton.setDisable(true);

            // Create and run background task
            Task<DecompressionResult> decompressTask = new Task<DecompressionResult>() {
                @Override
                protected DecompressionResult call() throws Exception {
                    try {
                        // Use the service for decompression
                        return compressionService.decompressFile(
                            inputPath, 
                            outputPath,
                            // Progress callback - fix parameter incompatibility with lambda
                            progress -> updateProgress(progress, 1.0),
                            // Status callback - fix parameter incompatibility with lambda
                            message -> updateMessage(message)
                        );
                    } catch (IOException | ClassNotFoundException e) {
                        LogUtils.error("Decompression failed", e);
                        updateMessage("Error during decompression!");
                        throw e;
                    }
                }
            };
            
            // Bind progress bar
            decompressProgressBar.progressProperty().bind(decompressTask.progressProperty());

            // Update status label
            decompressTask.messageProperty().addListener((obs, oldMsg, newMsg) -> updateStatus(newMsg));

            // Handle success
            decompressTask.setOnSucceeded(event -> {
                DecompressionResult result = decompressTask.getValue();
                
                // Update UI with results
                updateDecompressStatsArea(result.getStatsMessage());
                updateDecompressPieChart(result.getCompressedSize(), result.getDecompressedSize());
                
                String successMessage = String.format(
                    "File decompressed successfully.\nFrom: %s\nTo: %s\nTime: %s",
                    FileUtils.formatFileSize(result.getCompressedSize()),
                    FileUtils.formatFileSize(result.getDecompressedSize()),
                    PerformanceUtils.formatDuration(result.getProcessingTime()));
                
                LogUtils.info("Decompression successful: " + result.getInputFileName());
                
                showCompletionDialog("Decompression Successful", successMessage, AlertType.INFORMATION);
                decompressProgressBar.setVisible(false);
                compressButton.setDisable(false);
                decompressButton.setDisable(false);
            });

            // Handle failure
            decompressTask.setOnFailed(event -> {
                Throwable ex = decompressTask.getException();
                updateStatus("Decompression Error!");
                String errorMsg = (ex != null) ? ex.getMessage() : "Unknown error";
                showCompletionDialog("Decompression Error", "Failed to decompress file: " + errorMsg, AlertType.ERROR);
                decompressStatsTextArea.setText("Decompression failed. No statistics available.");
                decompressPieChart.setData(FXCollections.observableArrayList());
                System.err.println("Decompression Task Failed:");
                if (ex != null) {
                    ex.printStackTrace();
                    LogUtils.error("Decompression task failed", ex);
                }
                decompressProgressBar.setVisible(false);
                compressButton.setDisable(false);
                decompressButton.setDisable(false);
            });

            // Start the task
            new Thread(decompressTask).start();
        }
    }

    // --- Helper Methods ---

    /**
     * Generates an appropriate filename for the decompressed file.
     * If the input file ends with .huff, remove it.
     * If file exists, add a number to prevent overwriting.
     */
    private String generateDecompressedFilename(String inputPath) {
        if (inputPath.endsWith(".huff")) {
            String basePath = inputPath.substring(0, inputPath.length() - 5);
            
            // Check if file exists, and if so, add a number to prevent overwriting
            File outputFile = new File(basePath);
            int counter = 1;
            while (outputFile.exists()) {
                String nameWithoutExt = FileUtils.getFileNameWithoutExtension(basePath);
                String extension = FileUtils.getFileExtension(basePath);
                outputFile = new File(
                    FileUtils.getDirectory(basePath) + File.separator +
                    nameWithoutExt + "_" + counter + extension
                );
                counter++;
            }
            
            return outputFile.getAbsolutePath();
        } else {
            return inputPath + ".decomp";
        }
    }

    private void displayCodes(Map<Byte, Integer> freqMap) {
        // Rebuild the tree to get codes
        HuffmanNode root = com.yourcompany.huffman.core.HuffmanCoding.buildHuffmanTree(freqMap);
        Map<Byte, String> codesMap = com.yourcompany.huffman.core.HuffmanCoding.generateCodes(root);
        
        List<CodeEntry> entries = new ArrayList<>();
        codesMap.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    byte b = entry.getKey();
                    String charStr = StringUtils.formatByte(b);
                    entries.add(new CodeEntry(charStr, entry.getValue()));
                });
        
        Platform.runLater(() -> codesTable.setItems(FXCollections.observableArrayList(entries)));
    }

    private void displayHeaderInfo(HeaderInfo headerInfo) {
        ObservableList<HeaderEntry> headerData = FXCollections.observableArrayList();
        headerData.add(new HeaderEntry("Padding Bits", String.valueOf(headerInfo.getPaddingBits())));
        headerData.add(new HeaderEntry("Original Size", FileUtils.formatFileSize(headerInfo.getOriginalSize())));
        headerData.add(new HeaderEntry("Extension", headerInfo.getExtension().isEmpty() ? "<None>" : headerInfo.getExtension()));
        headerData.add(new HeaderEntry("Frequency Map", "(Serialized Object)"));
        headerData.add(new HeaderEntry("Header Size Field", "4 bytes"));
        headerData.add(new HeaderEntry("Header Data Size", FileUtils.formatFileSize(headerInfo.getHeaderSize())));

        Platform.runLater(() -> headerTable.setItems(headerData));
    }
    
    private void displayEmptyHeaderInfo() {
        ObservableList<HeaderEntry> headerData = FXCollections.observableArrayList();
        headerData.add(new HeaderEntry("Padding Bits", "0"));
        headerData.add(new HeaderEntry("Original Size", "0 bytes"));
        headerData.add(new HeaderEntry("Extension", "<N/A>"));
        headerData.add(new HeaderEntry("Frequency Map", "<Empty>"));
        headerData.add(new HeaderEntry("Header Size Field", "4 bytes"));
        headerData.add(new HeaderEntry("Header Data Size", "<Calculated>"));
        Platform.runLater(() -> headerTable.setItems(headerData));
    }

    private void updateStatus(String message) {
        Platform.runLater(() -> statusLabel.setText(message));
        // Log status update
        LogUtils.debug("Status update: " + message);
    }

    /**
     * Shows a modal dialog box (Alert) to the user.
     */
    private void showCompletionDialog(String title, String message, AlertType alertType) {
        Platform.runLater(() -> {
            Alert alert = new Alert(alertType);
            alert.setTitle(title);
            alert.setHeaderText(null); // No header text
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // Helper to update the COMPRESSION stats text area
    private void updateCompressStatsArea(String message) {
        Platform.runLater(() -> compressStatsTextArea.setText(message));
    }
    
    // Helper to update the COMPRESSION pie chart
    private void updateCompressPieChart(long originalSize, long compressedSize) {
        Platform.runLater(() -> {
            // Handle edge case where compressed might be >= original
            long finalOriginal = Math.max(0, originalSize);
            long finalCompressed = Math.max(0, compressedSize);
            
            ObservableList<PieChart.Data> pieChartData;
            if (finalOriginal == 0 && finalCompressed == 0) {
                pieChartData = FXCollections.observableArrayList(); // Empty
            } else {
                pieChartData = FXCollections.observableArrayList(
                        new PieChart.Data(String.format("Original (%s)", FileUtils.formatFileSize(finalOriginal)), finalOriginal),
                        new PieChart.Data(String.format("Compressed (%s)", FileUtils.formatFileSize(finalCompressed)), finalCompressed));
            }
            compressPieChart.setData(pieChartData);
        });
    }

    // Helper to update the DECOMPRESSION stats text area
    private void updateDecompressStatsArea(String message) {
        Platform.runLater(() -> decompressStatsTextArea.setText(message));
    }

    // Helper to update the DECOMPRESSION pie chart
    private void updateDecompressPieChart(long compressedSize, long decompressedSize) {
        Platform.runLater(() -> {
            long overhead = compressedSize - decompressedSize;
            // Handle edge cases inside the lambda using new variables
            long finalOverhead = Math.max(0, overhead);
            long finalDecompressedSize = Math.max(0, decompressedSize);
            
            ObservableList<PieChart.Data> pieChartData;
            // Prevent division by zero if both are zero (empty file case handled earlier, but defensive)
            if (finalDecompressedSize == 0 && finalOverhead == 0) {
                pieChartData = FXCollections.observableArrayList(); // Empty chart
            } else {
                pieChartData = FXCollections.observableArrayList(
                        new PieChart.Data(String.format("Data (%s)", FileUtils.formatFileSize(finalDecompressedSize)), finalDecompressedSize),
                        new PieChart.Data(String.format("Overhead (%s)", FileUtils.formatFileSize(finalOverhead)), finalOverhead));
            }
            
            decompressPieChart.setData(pieChartData);
        });
    }

    /**
     * Cleans up resources when the application is closing.
     */
    public void onClose() {
        if (musicPlayer != null) {
            musicPlayer.dispose();
        }
        // Add any other cleanup here
    }
} 
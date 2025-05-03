package com.yourcompany.huffman;

import com.yourcompany.huffman.gui.MainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Main application class for Huffman Coding GUI.
 */
public class MainApp extends Application {

    private MainController controller;

    @Override
    public void start(Stage primaryStage) throws IOException {
        URL fxmlLocation = getClass().getResource("/view/MainView.fxml");
        if (fxmlLocation == null) {
            fxmlLocation = getClass().getResource("/com/yourcompany/huffman/gui/MainView.fxml");
        }
        
        if (fxmlLocation == null) {
            // Try absolute path as a fallback
            URL classLocation = getClass().getResource(getClass().getSimpleName() + ".class");
            if (classLocation != null) {
                String path = classLocation.toString();
                String basePath = path.substring(0, path.lastIndexOf("com/yourcompany/huffman"));
                fxmlLocation = new URL(basePath + "view/MainView.fxml");
                System.out.println("Trying to load FXML from: " + fxmlLocation);
            }
        }
        
        if (fxmlLocation == null) {
            System.err.println("Cannot find FXML file. Make sure it's in the resources folder.");
            
            // Check for FXML file on disk as a last resort
            java.io.File fxmlFile = new java.io.File("src/main/resources/view/MainView.fxml");
            if (fxmlFile.exists()) {
                fxmlLocation = fxmlFile.toURI().toURL();
                System.out.println("Loading from file system: " + fxmlLocation);
            } else {
                System.exit(1);
            }
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);
        Scene scene = new Scene(fxmlLoader.load(), 1024, 768);
        controller = fxmlLoader.getController();

        // --- Link the CSS file --- 
        URL cssLocation = getClass().getResource("/view/style.css");
        if (cssLocation == null) {
            cssLocation = getClass().getResource("/com/yourcompany/huffman/gui/style.css");
        }
        
        if (cssLocation != null) {
            scene.getStylesheets().add(cssLocation.toExternalForm());
            System.out.println("CSS loaded successfully."); // Debug message
        } else {
            System.err.println("Warning: Cannot find style.css. Using default styles.");
        }
        // --------------------------

        primaryStage.setTitle("Huffman Coding Compression");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        
        // Handle application close
        primaryStage.setOnCloseRequest(event -> {
            controller.onClose();
        });
        
        primaryStage.show();
    }

    @Override
    public void stop() {
        // Perform cleanup when application stops
        if (controller != null) {
            controller.onClose();
        }
    }

    /**
     * Main method to launch the application.
     */
    public static void main(String[] args) {
        // Make sure to include --module-path and --add-modules in VM args:
        // --module-path /path/to/javafx-sdk/lib --add-modules=javafx.controls,javafx.fxml,javafx.media
        launch(args);
    }
} 
package com.yourcompany.huffman.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;

/**
 * Utility class for common file operations.
 */
public class FileUtils {
    
    private static final String[] SIZE_UNITS = {"bytes", "KB", "MB", "GB", "TB"};
    private static final DecimalFormat SIZE_FORMAT = new DecimalFormat("#,##0.##");
    private static final long KB = 1024;
    private static final long MB = KB * 1024;
    private static final long GB = MB * 1024;
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private FileUtils() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Gets the file extension from a file path.
     * 
     * @param filePath Path to file
     * @return The file extension (including the dot) or empty string if no extension
     */
    public static String getFileExtension(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        
        String fileName = new File(filePath).getName();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex);
        }
        return "";
    }
    
    /**
     * Gets just the name of the file without extension.
     * 
     * @param filePath Path to file
     * @return The file name without extension
     */
    public static String getFileNameWithoutExtension(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        
        String fileName = new File(filePath).getName();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            return fileName.substring(0, lastDotIndex);
        }
        return fileName;
    }
    
    /**
     * Generates a new file path for the compressed version of a file.
     * 
     * @param inputPath Original file path
     * @param extension Extension to add
     * @return New file path with the given extension
     */
    public static String getOutputPath(String inputPath, String extension) {
        if (inputPath == null || inputPath.isEmpty()) {
            throw new IllegalArgumentException("Input path cannot be null or empty");
        }
        
        return inputPath + extension;
    }
    
    /**
     * Formats a file size into a human-readable format.
     * 
     * @param size Size in bytes
     * @return Formatted size with appropriate unit (bytes, KB, MB, etc.)
     */
    public static String formatFileSize(long size) {
        if (size <= 0) {
            return "0 bytes";
        }
        
        int digitGroup = (int) (Math.log10(size) / Math.log10(1024));
        if (digitGroup >= SIZE_UNITS.length) {
            digitGroup = SIZE_UNITS.length - 1;
        }
        
        double scaledSize = size / Math.pow(1024, digitGroup);
        return SIZE_FORMAT.format(scaledSize) + " " + SIZE_UNITS[digitGroup];
    }
    
    /**
     * Checks if a file exists and is readable.
     * 
     * @param filePath Path to check
     * @return true if the file exists and is readable
     */
    public static boolean isFileReadable(String filePath) {
        File file = new File(filePath);
        return file.exists() && file.isFile() && file.canRead();
    }
    
    /**
     * Checks if a directory can be written to.
     * 
     * @param directoryPath Path to directory
     * @return true if the directory exists and is writable
     */
    public static boolean isDirectoryWritable(String directoryPath) {
        File dir = new File(directoryPath);
        return dir.exists() && dir.isDirectory() && dir.canWrite();
    }
    
    /**
     * Ensures a directory exists, creating it if necessary.
     * 
     * @param directoryPath Path to ensure exists
     * @return true if directory exists or was created, false otherwise
     */
    public static boolean ensureDirectoryExists(String directoryPath) {
        File dir = new File(directoryPath);
        if (dir.exists()) {
            return dir.isDirectory();
        }
        return dir.mkdirs();
    }
    
    /**
     * Gets a directory path from a file path.
     * 
     * @param filePath Path to file
     * @return The parent directory path
     */
    public static String getDirectory(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            return "";
        }
        
        File file = new File(filePath);
        File parent = file.getParentFile();
        return parent != null ? parent.getAbsolutePath() : "";
    }
    
    /**
     * Creates a backup of a file with .bak extension.
     * 
     * @param filePath Path to file to back up
     * @return true if backup was successful
     */
    public static boolean createBackup(String filePath) {
        if (!isFileReadable(filePath)) {
            return false;
        }
        
        try {
            Path source = Paths.get(filePath);
            Path target = Paths.get(filePath + ".bak");
            Files.copy(source, target);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * Gets the size of a file.
     * 
     * @param filePath The path to the file
     * @return The size of the file in bytes, or -1 if the file doesn't exist
     */
    public static long getFileSize(String filePath) {
        File file = new File(filePath);
        return file.exists() ? file.length() : -1;
    }
    
    /**
     * Checks if a file exists.
     * 
     * @param filePath The path to the file
     * @return true if the file exists, false otherwise
     */
    public static boolean fileExists(String filePath) {
        return new File(filePath).exists();
    }
    
    /**
     * Returns the filename without the path.
     * 
     * @param filePath The path to the file
     * @return The filename
     */
    public static String getFileName(String filePath) {
        return new File(filePath).getName();
    }

    /**
     * Copies the contents of a file to another file.
     * 
     * @param sourcePath The source file path
     * @param destPath   The destination file path
     * @throws IOException If an I/O error occurs
     */
    public static void copyFile(String sourcePath, String destPath) throws IOException {
        try (FileInputStream fis = new FileInputStream(sourcePath);
             FileOutputStream fos = new FileOutputStream(destPath)) {
            
            byte[] buffer = new byte[8192];
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }
    
    /**
     * Deletes a file.
     * 
     * @param filePath The path to the file
     * @return true if the file was deleted, false otherwise
     */
    public static boolean deleteFile(String filePath) {
        return new File(filePath).delete();
    }
    
    /**
     * Creates all directories in the path if they don't exist.
     * 
     * @param directoryPath The directory path
     * @return true if the directory exists or was created, false otherwise
     */
    public static boolean createDirectory(String directoryPath) {
        File directory = new File(directoryPath);
        return directory.exists() || directory.mkdirs();
    }
    
    /**
     * Returns the parent directory of a file.
     * 
     * @param filePath The path to the file
     * @return The parent directory path, or null if there is no parent
     */
    public static String getParentDirectory(String filePath) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        return (parent != null) ? parent.getPath() : null;
    }
    
    /**
     * Checks if a file has a specific extension.
     * 
     * @param filePath  The path to the file
     * @param extension The extension to check (with or without the dot)
     * @return true if the file has the specified extension, false otherwise
     */
    public static boolean hasExtension(String filePath, String extension) {
        String fileExt = getFileExtension(filePath);
        String extToCheck = extension.startsWith(".") ? extension : "." + extension;
        return fileExt.equalsIgnoreCase(extToCheck);
    }
} 
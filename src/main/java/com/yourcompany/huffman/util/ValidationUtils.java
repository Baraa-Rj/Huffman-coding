package com.yourcompany.huffman.util;

import java.io.File;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Utility class for validation operations.
 */
public class ValidationUtils {
    
    private static final Pattern VALID_FILENAME_PATTERN = Pattern.compile("[^\\\\/:*?\"<>|]+");
    private static final int MAX_FILENAME_LENGTH = 255;
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private ValidationUtils() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Validates that a file exists and is readable.
     * 
     * @param filePath The file path to validate
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If file doesn't exist or isn't readable
     */
    public static void validateFileReadable(String filePath, String errorMessage) {
        if (filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException(errorMessage + ": Path is null or empty");
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IllegalArgumentException(errorMessage + ": File does not exist: " + filePath);
        }
        
        if (!file.isFile()) {
            throw new IllegalArgumentException(errorMessage + ": Path is not a file: " + filePath);
        }
        
        if (!file.canRead()) {
            throw new IllegalArgumentException(errorMessage + ": File is not readable: " + filePath);
        }
    }
    
    /**
     * Validates that a directory exists and is writable.
     * 
     * @param dirPath The directory path to validate
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If directory doesn't exist or isn't writable
     */
    public static void validateDirectoryWritable(String dirPath, String errorMessage) {
        if (dirPath == null || dirPath.isEmpty()) {
            throw new IllegalArgumentException(errorMessage + ": Path is null or empty");
        }
        
        File dir = new File(dirPath);
        if (!dir.exists()) {
            throw new IllegalArgumentException(errorMessage + ": Directory does not exist: " + dirPath);
        }
        
        if (!dir.isDirectory()) {
            throw new IllegalArgumentException(errorMessage + ": Path is not a directory: " + dirPath);
        }
        
        if (!dir.canWrite()) {
            throw new IllegalArgumentException(errorMessage + ": Directory is not writable: " + dirPath);
        }
    }
    
    /**
     * Validates that a parent directory exists and is writable.
     * 
     * @param filePath The file path whose parent directory should be validated
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If parent directory doesn't exist or isn't writable
     */
    public static void validateParentDirWritable(String filePath, String errorMessage) {
        if (filePath == null || filePath.isEmpty()) {
            throw new IllegalArgumentException(errorMessage + ": Path is null or empty");
        }
        
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        
        if (parentDir == null) {
            throw new IllegalArgumentException(errorMessage + ": Cannot determine parent directory");
        }
        
        validateDirectoryWritable(parentDir.getAbsolutePath(), errorMessage);
    }
    
    /**
     * Validates that a filename is valid (no illegal characters and not too long).
     * 
     * @param filename The filename to validate
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If filename is invalid
     */
    public static void validateFilename(String filename, String errorMessage) {
        if (filename == null || filename.isEmpty()) {
            throw new IllegalArgumentException(errorMessage + ": Filename is null or empty");
        }
        
        if (filename.length() > MAX_FILENAME_LENGTH) {
            throw new IllegalArgumentException(errorMessage + ": Filename too long (max " + MAX_FILENAME_LENGTH + " chars)");
        }
        
        if (!VALID_FILENAME_PATTERN.matcher(filename).matches()) {
            throw new IllegalArgumentException(errorMessage + ": Filename contains invalid characters");
        }
    }
    
    /**
     * Validates a frequency map (not null and not empty).
     * 
     * @param freqMap The frequency map to validate
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If frequency map is null or empty
     */
    public static void validateFrequencyMap(Map<Byte, Integer> freqMap, String errorMessage) {
        if (freqMap == null) {
            throw new IllegalArgumentException(errorMessage + ": Frequency map is null");
        }
        
        if (freqMap.isEmpty()) {
            throw new IllegalArgumentException(errorMessage + ": Frequency map is empty");
        }
        
        for (Map.Entry<Byte, Integer> entry : freqMap.entrySet()) {
            if (entry.getValue() <= 0) {
                throw new IllegalArgumentException(errorMessage + ": Invalid frequency (" + entry.getValue() + ") for byte value " + entry.getKey());
            }
        }
    }
    
    /**
     * Validates that a given extension is in the correct format.
     * 
     * @param extension The extension to validate (should start with a dot)
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If extension is invalid
     */
    public static void validateExtension(String extension, String errorMessage) {
        if (extension == null) {
            throw new IllegalArgumentException(errorMessage + ": Extension is null");
        }
        
        if (!extension.isEmpty() && !extension.startsWith(".")) {
            throw new IllegalArgumentException(errorMessage + ": Extension should start with a dot");
        }
        
        if (!extension.isEmpty()) {
            validateFilename(extension.substring(1), errorMessage);
        }
    }
    
    /**
     * Validates that a Huffman code string contains only 0s and 1s.
     * 
     * @param code The code string to validate
     * @param errorMessage The error message prefix if validation fails
     * @throws IllegalArgumentException If code is invalid
     */
    public static void validateHuffmanCode(String code, String errorMessage) {
        if (code == null || code.isEmpty()) {
            throw new IllegalArgumentException(errorMessage + ": Code is null or empty");
        }
        
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            if (c != '0' && c != '1') {
                throw new IllegalArgumentException(errorMessage + ": Code contains invalid character: " + c);
            }
        }
    }
} 
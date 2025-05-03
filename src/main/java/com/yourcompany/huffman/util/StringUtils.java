package com.yourcompany.huffman.util;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Utility class for string manipulation operations.
 */
public class StringUtils {
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private StringUtils() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Truncates a string to a maximum length, adding an ellipsis if truncated.
     * 
     * @param input The input string
     * @param maxLength The maximum length
     * @return The truncated string
     */
    public static String truncate(String input, int maxLength) {
        if (input == null) {
            return "";
        }
        
        if (input.length() <= maxLength) {
            return input;
        }
        
        if (maxLength <= 3) {
            return input.substring(0, maxLength);
        }
        
        return input.substring(0, maxLength - 3) + "...";
    }
    
    /**
     * Repeats a string n times.
     * 
     * @param input The string to repeat
     * @param times The number of times to repeat
     * @return The repeated string
     */
    public static String repeat(String input, int times) {
        if (input == null || times <= 0) {
            return "";
        }
        
        StringBuilder result = new StringBuilder(input.length() * times);
        for (int i = 0; i < times; i++) {
            result.append(input);
        }
        
        return result.toString();
    }
    
    /**
     * Centers a string in a field of a given width.
     * 
     * @param input The string to center
     * @param width The field width
     * @param padChar The character to pad with
     * @return The centered string
     */
    public static String center(String input, int width, char padChar) {
        if (input == null) {
            input = "";
        }
        
        if (input.length() >= width) {
            return input;
        }
        
        int leftPadding = (width - input.length()) / 2;
        int rightPadding = width - input.length() - leftPadding;
        
        StringBuilder result = new StringBuilder(width);
        for (int i = 0; i < leftPadding; i++) {
            result.append(padChar);
        }
        
        result.append(input);
        
        for (int i = 0; i < rightPadding; i++) {
            result.append(padChar);
        }
        
        return result.toString();
    }
    
    /**
     * Converts a byte array to a hex string.
     * 
     * @param bytes The byte array
     * @return The hex string
     */
    public static String bytesToHex(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            result.append(String.format("%02X", b));
        }
        
        return result.toString();
    }
    
    /**
     * Converts a hex string to a byte array.
     * 
     * @param hex The hex string
     * @return The byte array
     * @throws IllegalArgumentException If the hex string is invalid
     */
    public static byte[] hexToBytes(String hex) {
        if (hex == null || hex.isEmpty()) {
            return new byte[0];
        }
        
        if (hex.length() % 2 != 0) {
            throw new IllegalArgumentException("Hex string must have an even length");
        }
        
        byte[] result = new byte[hex.length() / 2];
        
        for (int i = 0; i < result.length; i++) {
            int high = Character.digit(hex.charAt(i * 2), 16);
            int low = Character.digit(hex.charAt(i * 2 + 1), 16);
            
            if (high == -1 || low == -1) {
                throw new IllegalArgumentException("Invalid hex string");
            }
            
            result[i] = (byte) ((high << 4) | low);
        }
        
        return result;
    }
    
    /**
     * Formats a string for displaying a byte value, using ASCII representation for printable chars.
     * 
     * @param b The byte value
     * @return A formatted string
     */
    public static String formatByte(byte b) {
        if (b >= 32 && b <= 126) { // Printable ASCII
            return String.format("'%c' (0x%02X)", (char) b, b);
        } else {
            return String.format("0x%02X", b);
        }
    }
    
    /**
     * Formats a map of byte frequencies for display.
     * 
     * @param freqMap The frequency map
     * @param maxEntries Maximum number of entries to include
     * @return A formatted string
     */
    public static String formatFrequencyMap(Map<Byte, Integer> freqMap, int maxEntries) {
        if (freqMap == null || freqMap.isEmpty()) {
            return "Empty frequency map";
        }
        
        StringBuilder result = new StringBuilder("Frequency Map (");
        result.append(freqMap.size()).append(" entries):\n");
        
        // Sort by frequency (descending)
        Map<Byte, Integer> sortedMap = freqMap.entrySet().stream()
                .sorted(Map.Entry.<Byte, Integer>comparingByValue().reversed())
                .limit(maxEntries)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        java.util.LinkedHashMap::new
                ));
        
        for (Map.Entry<Byte, Integer> entry : sortedMap.entrySet()) {
            result.append(formatByte(entry.getKey()))
                  .append(": ")
                  .append(entry.getValue())
                  .append("\n");
        }
        
        if (freqMap.size() > maxEntries) {
            result.append("... and ")
                  .append(freqMap.size() - maxEntries)
                  .append(" more entries");
        }
        
        return result.toString();
    }
    
    /**
     * Converts a byte array to a UTF-8 string.
     * 
     * @param bytes The byte array
     * @return The UTF-8 string
     */
    public static String bytesToUtf8(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        
        return new String(bytes, StandardCharsets.UTF_8);
    }
    
    /**
     * Converts a UTF-8 string to a byte array.
     * 
     * @param text The UTF-8 string
     * @return The byte array
     */
    public static byte[] utf8ToBytes(String text) {
        if (text == null) {
            return new byte[0];
        }
        
        return text.getBytes(StandardCharsets.UTF_8);
    }
    
    /**
     * Returns a string representation of the given byte array,
     * truncating if necessary.
     * 
     * @param bytes The byte array
     * @param maxLength Maximum number of bytes to include
     * @return A string representation
     */
    public static String bytesToString(byte[] bytes, int maxLength) {
        if (bytes == null) {
            return "null";
        }
        
        if (bytes.length == 0) {
            return "[]";
        }
        
        if (bytes.length <= maxLength) {
            return Arrays.toString(bytes);
        }
        
        byte[] truncated = Arrays.copyOf(bytes, maxLength);
        String representation = Arrays.toString(truncated);
        return representation.substring(0, representation.length() - 1) + ", ...]";
    }
} 
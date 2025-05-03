package com.yourcompany.huffman.util;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for performance measurement operations.
 */
public class PerformanceUtils {
    
    private static final Map<String, Long> startTimes = new HashMap<>();
    private static final Map<String, Long> measurements = new HashMap<>();
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private PerformanceUtils() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Starts a timer with the given name.
     * 
     * @param timerName The name of the timer
     * @throws IllegalArgumentException If timer with this name is already running
     */
    public static void startTimer(String timerName) {
        if (timerName == null || timerName.isEmpty()) {
            throw new IllegalArgumentException("Timer name cannot be null or empty");
        }
        
        if (startTimes.containsKey(timerName)) {
            throw new IllegalArgumentException("Timer already started: " + timerName);
        }
        
        startTimes.put(timerName, System.nanoTime());
    }
    
    /**
     * Stops a timer with the given name and returns the elapsed time in milliseconds.
     * 
     * @param timerName The name of the timer
     * @return The elapsed time in milliseconds
     * @throws IllegalArgumentException If timer with this name is not running
     */
    public static long stopTimer(String timerName) {
        if (timerName == null || timerName.isEmpty()) {
            throw new IllegalArgumentException("Timer name cannot be null or empty");
        }
        
        Long startTime = startTimes.remove(timerName);
        if (startTime == null) {
            throw new IllegalArgumentException("Timer not started: " + timerName);
        }
        
        long elapsedNanos = System.nanoTime() - startTime;
        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(elapsedNanos);
        
        // Store the measurement
        measurements.put(timerName, elapsedMillis);
        
        return elapsedMillis;
    }
    
    /**
     * Gets the last measurement for the given timer name.
     * 
     * @param timerName The name of the timer
     * @return The last measured time in milliseconds
     * @throws IllegalArgumentException If no measurement exists for this timer
     */
    public static long getLastMeasurement(String timerName) {
        if (timerName == null || timerName.isEmpty()) {
            throw new IllegalArgumentException("Timer name cannot be null or empty");
        }
        
        Long measurement = measurements.get(timerName);
        if (measurement == null) {
            throw new IllegalArgumentException("No measurement for timer: " + timerName);
        }
        
        return measurement;
    }
    
    /**
     * Checks if a timer with the given name is currently running.
     * 
     * @param timerName The name of the timer
     * @return true if the timer is running, false otherwise
     */
    public static boolean isTimerRunning(String timerName) {
        if (timerName == null || timerName.isEmpty()) {
            return false;
        }
        
        return startTimes.containsKey(timerName);
    }
    
    /**
     * Executes a runnable and measures its execution time.
     * 
     * @param timerName The name to use for the timer
     * @param runnable The code to execute and measure
     * @return The execution time in milliseconds
     */
    public static long measureExecution(String timerName, Runnable runnable) {
        startTimer(timerName);
        try {
            runnable.run();
        } finally {
            return stopTimer(timerName);
        }
    }
    
    /**
     * Formats a time duration in milliseconds to a human-readable string.
     * 
     * @param millis The time in milliseconds
     * @return A formatted string (e.g., "5m 30s 200ms")
     */
    public static String formatDuration(long millis) {
        if (millis < 0) {
            return "0ms";
        }
        
        long minutes = TimeUnit.MILLISECONDS.toMinutes(millis);
        millis -= TimeUnit.MINUTES.toMillis(minutes);
        
        long seconds = TimeUnit.MILLISECONDS.toSeconds(millis);
        millis -= TimeUnit.SECONDS.toMillis(seconds);
        
        StringBuilder result = new StringBuilder();
        boolean addSpace = false;
        
        if (minutes > 0) {
            result.append(minutes).append("m");
            addSpace = true;
        }
        
        if (seconds > 0) {
            if (addSpace) {
                result.append(" ");
            }
            result.append(seconds).append("s");
            addSpace = true;
        }
        
        if (millis > 0 || result.length() == 0) {
            if (addSpace) {
                result.append(" ");
            }
            result.append(millis).append("ms");
        }
        
        return result.toString();
    }
    
    /**
     * Calculates the compression ratio.
     * 
     * @param originalSize The original size in bytes
     * @param compressedSize The compressed size in bytes
     * @return The compression ratio (compressedSize / originalSize)
     */
    public static double calculateCompressionRatio(long originalSize, long compressedSize) {
        if (originalSize <= 0) {
            return 0.0;
        }
        
        return (double) compressedSize / originalSize;
    }
    
    /**
     * Calculates the space saving percentage.
     * 
     * @param originalSize The original size in bytes
     * @param compressedSize The compressed size in bytes
     * @return The space saving percentage (0-100)
     */
    public static double calculateSpaceSaving(long originalSize, long compressedSize) {
        if (originalSize <= 0) {
            return 0.0;
        }
        
        return (1.0 - (double) compressedSize / originalSize) * 100.0;
    }
    
    /**
     * Clears all stored timers and measurements.
     */
    public static void clearAll() {
        startTimes.clear();
        measurements.clear();
    }
} 
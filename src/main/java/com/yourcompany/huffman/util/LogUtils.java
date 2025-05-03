package com.yourcompany.huffman.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Utility class for logging operations.
 */
public class LogUtils {
    
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    private static final String LOG_DIRECTORY = "logs";
    private static final String DEFAULT_LOG_FILE = "huffman.log";
    
    private static LogLevel currentLogLevel = LogLevel.INFO;
    private static PrintWriter logWriter;
    private static boolean consoleOutput = true;
    
    /**
     * Enum for log levels.
     */
    public enum LogLevel {
        DEBUG(0, "DEBUG"),
        INFO(1, "INFO"),
        WARN(2, "WARN"),
        ERROR(3, "ERROR");
        
        private final int level;
        private final String prefix;
        
        LogLevel(int level, String prefix) {
            this.level = level;
            this.prefix = prefix;
        }
        
        public int getLevel() {
            return level;
        }
        
        public String getPrefix() {
            return prefix;
        }
    }
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private LogUtils() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Initializes the logger.
     * 
     * @return true if initialization was successful
     */
    public static boolean initialize() {
        return initialize(DEFAULT_LOG_FILE);
    }
    
    /**
     * Initializes the logger with a specific log file.
     * 
     * @param logFileName The name of the log file
     * @return true if initialization was successful
     */
    public static boolean initialize(String logFileName) {
        try {
            // Create logs directory if it doesn't exist
            File logDir = new File(LOG_DIRECTORY);
            if (!logDir.exists() && !logDir.mkdirs()) {
                System.err.println("Failed to create log directory");
                return false;
            }
            
            // Create or append to log file
            File logFile = new File(logDir, logFileName);
            logWriter = new PrintWriter(new FileWriter(logFile, true), true);
            
            // Log startup message
            logWriter.println("\n-------------- Log Started at " + DATE_FORMAT.format(new Date()) + " --------------");
            return true;
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Sets the current log level.
     * 
     * @param level The new log level
     */
    public static void setLogLevel(LogLevel level) {
        currentLogLevel = level;
    }
    
    /**
     * Enables or disables console output.
     * 
     * @param enabled true to enable console output, false to disable
     */
    public static void setConsoleOutput(boolean enabled) {
        consoleOutput = enabled;
    }
    
    /**
     * Logs a debug message.
     * 
     * @param message The message to log
     */
    public static void debug(String message) {
        log(LogLevel.DEBUG, message);
    }
    
    /**
     * Logs an info message.
     * 
     * @param message The message to log
     */
    public static void info(String message) {
        log(LogLevel.INFO, message);
    }
    
    /**
     * Logs a warning message.
     * 
     * @param message The message to log
     */
    public static void warn(String message) {
        log(LogLevel.WARN, message);
    }
    
    /**
     * Logs an error message.
     * 
     * @param message The message to log
     */
    public static void error(String message) {
        log(LogLevel.ERROR, message);
    }
    
    /**
     * Logs an error message with an exception.
     * 
     * @param message The message to log
     * @param throwable The exception to log
     */
    public static void error(String message, Throwable throwable) {
        log(LogLevel.ERROR, message + ": " + throwable.getMessage());
        if (logWriter != null) {
            throwable.printStackTrace(logWriter);
        }
        if (consoleOutput) {
            throwable.printStackTrace(System.err);
        }
    }
    
    /**
     * Logs a message at the specified level.
     * 
     * @param level The log level
     * @param message The message to log
     */
    private static void log(LogLevel level, String message) {
        if (level.getLevel() < currentLogLevel.getLevel()) {
            return;
        }
        
        String timestamp = DATE_FORMAT.format(new Date());
        String formattedMessage = String.format("[%s] [%s] %s", timestamp, level.getPrefix(), message);
        
        if (logWriter != null) {
            logWriter.println(formattedMessage);
        }
        
        if (consoleOutput) {
            if (level == LogLevel.ERROR) {
                System.err.println(formattedMessage);
            } else {
                System.out.println(formattedMessage);
            }
        }
    }
    
    /**
     * Closes the logger.
     */
    public static void shutdown() {
        if (logWriter != null) {
            logWriter.println("-------------- Log Stopped at " + DATE_FORMAT.format(new Date()) + " --------------\n");
            logWriter.close();
            logWriter = null;
        }
    }
} 
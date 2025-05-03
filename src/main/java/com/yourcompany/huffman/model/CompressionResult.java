package com.yourcompany.huffman.model;

import java.util.Map;

/**
 * Model class to store results of compression operations.
 */
public class CompressionResult {
    private final String inputFileName;
    private final String outputFileName;
    private final long originalSize;
    private final long compressedSize;
    private final double ratio;
    private final long processingTime;
    private final Map<Byte, Integer> frequencyMap;
    private final HeaderInfo headerInfo;
    
    public CompressionResult(
            String inputFileName, 
            String outputFileName, 
            long originalSize, 
            long compressedSize, 
            double ratio, 
            long processingTime,
            Map<Byte, Integer> frequencyMap,
            HeaderInfo headerInfo) {
        this.inputFileName = inputFileName;
        this.outputFileName = outputFileName;
        this.originalSize = originalSize;
        this.compressedSize = compressedSize;
        this.ratio = ratio;
        this.processingTime = processingTime;
        this.frequencyMap = frequencyMap;
        this.headerInfo = headerInfo;
    }

    public String getInputFileName() {
        return inputFileName;
    }

    public String getOutputFileName() {
        return outputFileName;
    }

    public long getOriginalSize() {
        return originalSize;
    }

    public long getCompressedSize() {
        return compressedSize;
    }

    public double getRatio() {
        return ratio;
    }

    public long getProcessingTime() {
        return processingTime;
    }

    public Map<Byte, Integer> getFrequencyMap() {
        return frequencyMap;
    }
    
    public HeaderInfo getHeaderInfo() {
        return headerInfo;
    }
    
    /**
     * Creates a formatted statistics message.
     */
    public String getStatsMessage() {
        return String.format(
            "Input File: %s%n" +
            "Original Size: %,d bytes%n" +
            "Compressed File: %s%n" +
            "Compressed Size: %,d bytes%n" +
            "Ratio: %.2f%n" +
            "Time: %d ms",
            inputFileName, originalSize,
            outputFileName, compressedSize,
            ratio, processingTime);
    }
} 
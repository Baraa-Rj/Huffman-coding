package com.yourcompany.huffman.model;

/**
 * Model class to store results of decompression operations.
 */
public class DecompressionResult {
    private final String inputFileName;
    private final String outputFileName;
    private final long compressedSize;
    private final long decompressedSize;
    private final long processingTime;

    public DecompressionResult(
            String inputFileName,
            String outputFileName,
            long compressedSize,
            long decompressedSize,
            long processingTime) {
        this.inputFileName = inputFileName;
        this.outputFileName = outputFileName;
        this.compressedSize = compressedSize;
        this.decompressedSize = decompressedSize;
        this.processingTime = processingTime;
    }

    public String getInputFileName() {
        return inputFileName;
    }

    public String getOutputFileName() {
        return outputFileName;
    }

    public long getCompressedSize() {
        return compressedSize;
    }

    public long getDecompressedSize() {
        return decompressedSize;
    }

    public long getProcessingTime() {
        return processingTime;
    }
    
    /**
     * Creates a formatted statistics message.
     */
    public String getStatsMessage() {
        return String.format(
            "Input File: %s%n" +
            "Compressed Size: %,d bytes%n" +
            "Output File: %s%n" +
            "Decompressed Size: %,d bytes%n" +
            "Time: %d ms",
            inputFileName, compressedSize,
            outputFileName, decompressedSize,
            processingTime);
    }
} 
package com.yourcompany.huffman.util;

import com.yourcompany.huffman.core.HuffmanNode;
import com.yourcompany.huffman.model.CompressionResult;

import java.util.Comparator;
import java.util.Map;

/**
 * Utility class for analyzing compression results using custom data structures.
 */
public class CompressionAnalyzer {
    
    /**
     * Class representing code entry with frequency information.
     */
    public static class CodeAnalysis {
        private final byte symbol;
        private final String code;
        private final int frequency;
        private final double percentage;
        
        public CodeAnalysis(byte symbol, String code, int frequency, double percentage) {
            this.symbol = symbol;
            this.code = code;
            this.frequency = frequency;
            this.percentage = percentage;
        }
        
        public byte getSymbol() {
            return symbol;
        }
        
        public String getCode() {
            return code;
        }
        
        public int getFrequency() {
            return frequency;
        }
        
        public double getPercentage() {
            return percentage;
        }
        
        @Override
        public String toString() {
            return String.format("%s: code='%s', freq=%d (%.2f%%)", 
                StringUtils.formatByte(symbol), code, frequency, percentage);
        }
    }
    
    /**
     * Private constructor to prevent instantiation.
     */
    private CompressionAnalyzer() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Calculates the average code length weighted by frequency.
     *
     * @param freqMap The frequency map
     * @param codesMap The Huffman codes map
     * @return The average code length
     */
    public static double calculateAverageCodeLength(Map<Byte, Integer> freqMap, Map<Byte, String> codesMap) {
        if (freqMap == null || codesMap == null || freqMap.isEmpty() || codesMap.isEmpty()) {
            return 0.0;
        }
        
        long totalSymbols = 0;
        long weightedSum = 0;
        
        for (Map.Entry<Byte, Integer> entry : freqMap.entrySet()) {
            byte symbol = entry.getKey();
            int frequency = entry.getValue();
            String code = codesMap.get(symbol);
            
            if (code != null) {
                totalSymbols += frequency;
                weightedSum += (long) frequency * code.length();
            }
        }
        
        return totalSymbols > 0 ? (double) weightedSum / totalSymbols : 0.0;
    }
    
    /**
     * Gets a sorted list of code analysis entries based on frequency.
     *
     * @param compressionResult The compression result
     * @return List of code analysis entries sorted by frequency (descending)
     */
    public static CustomArrayList<CodeAnalysis> getCodesAnalysis(CompressionResult compressionResult) {
        if (compressionResult == null) {
            return new CustomArrayList<>();
        }
        
        Map<Byte, Integer> freqMap = compressionResult.getFrequencyMap();
        
        // Rebuild the Huffman tree and regenerate codes
        HuffmanNode root = com.yourcompany.huffman.core.HuffmanCoding.buildHuffmanTree(freqMap);
        Map<Byte, String> codesMap = com.yourcompany.huffman.core.HuffmanCoding.generateCodes(root);
        
        // Calculate total symbols for percentage
        long totalSymbols = 0;
        for (int freq : freqMap.values()) {
            totalSymbols += freq;
        }
        
        // Create analysis entries
        CustomArrayList<CodeAnalysis> analysisList = new CustomArrayList<>();
        for (Map.Entry<Byte, String> entry : codesMap.entrySet()) {
            byte symbol = entry.getKey();
            String code = entry.getValue();
            int frequency = freqMap.getOrDefault(symbol, 0);
            double percentage = totalSymbols > 0 ? (frequency * 100.0 / totalSymbols) : 0.0;
            
            analysisList.add(new CodeAnalysis(symbol, code, frequency, percentage));
        }
        
        // Sort by frequency (descending)
        // We need to manually sort our CustomArrayList
        sortByFrequencyDescending(analysisList);
        
        return analysisList;
    }
    
    /**
     * Sorts the analysis list by frequency in descending order.
     * Implements a simple insertion sort algorithm.
     *
     * @param list The list to sort
     */
    private static void sortByFrequencyDescending(CustomArrayList<CodeAnalysis> list) {
        int n = list.size();
        for (int i = 1; i < n; i++) {
            CodeAnalysis key = list.get(i);
            int j = i - 1;
            
            // Move elements greater than key to one position ahead of their current position
            while (j >= 0 && list.get(j).getFrequency() < key.getFrequency()) {
                list.set(j + 1, list.get(j));
                j = j - 1;
            }
            list.set(j + 1, key);
        }
    }
    
    /**
     * Calculates entropy of the input data in bits per symbol.
     * Shannon entropy formula: -Σ(p_i * log_2(p_i))
     *
     * @param freqMap The frequency map
     * @return The calculated entropy
     */
    public static double calculateEntropy(Map<Byte, Integer> freqMap) {
        if (freqMap == null || freqMap.isEmpty()) {
            return 0.0;
        }
        
        long totalSymbols = 0;
        for (int frequency : freqMap.values()) {
            totalSymbols += frequency;
        }
        
        double entropy = 0.0;
        for (int frequency : freqMap.values()) {
            double probability = (double) frequency / totalSymbols;
            entropy -= probability * (Math.log(probability) / Math.log(2));
        }
        
        return entropy;
    }
    
    /**
     * Calculates efficiency of the Huffman coding as a percentage.
     * Efficiency = Entropy / Average Code Length * 100%
     *
     * @param freqMap The frequency map
     * @param codesMap The Huffman codes map
     * @return The coding efficiency percentage
     */
    public static double calculateEfficiency(Map<Byte, Integer> freqMap, Map<Byte, String> codesMap) {
        double entropy = calculateEntropy(freqMap);
        double avgCodeLength = calculateAverageCodeLength(freqMap, codesMap);
        
        return avgCodeLength > 0 ? (entropy / avgCodeLength * 100.0) : 0.0;
    }
    
    /**
     * Generates a detailed compression report using custom data structures.
     *
     * @param compressionResult The compression result
     * @return A formatted string containing the report
     */
    public static String generateCompressionReport(CompressionResult compressionResult) {
        if (compressionResult == null) {
            return "No compression data available";
        }
        
        StringBuilder report = new StringBuilder();
        report.append("=== Huffman Compression Report ===\n\n");
        
        // Basic file info
        report.append("Input File: ").append(compressionResult.getInputFileName()).append("\n");
        report.append("Compressed File: ").append(compressionResult.getOutputFileName()).append("\n");
        report.append("Original Size: ").append(FileUtils.formatFileSize(compressionResult.getOriginalSize())).append("\n");
        report.append("Compressed Size: ").append(FileUtils.formatFileSize(compressionResult.getCompressedSize())).append("\n");
        report.append("Compression Ratio: ").append(String.format("%.4f", compressionResult.getRatio())).append("\n");
        report.append("Space Saving: ").append(String.format("%.2f%%", PerformanceUtils.calculateSpaceSaving(
            compressionResult.getOriginalSize(), compressionResult.getCompressedSize()))).append("\n");
        report.append("Processing Time: ").append(PerformanceUtils.formatDuration(compressionResult.getProcessingTime())).append("\n\n");
        
        // Get frequency map and rebuild codes
        Map<Byte, Integer> freqMap = compressionResult.getFrequencyMap();
        HuffmanNode root = com.yourcompany.huffman.core.HuffmanCoding.buildHuffmanTree(freqMap);
        Map<Byte, String> codesMap = com.yourcompany.huffman.core.HuffmanCoding.generateCodes(root);
        
        // Entropy and efficiency information
        double entropy = calculateEntropy(freqMap);
        double avgCodeLength = calculateAverageCodeLength(freqMap, codesMap);
        double efficiency = calculateEfficiency(freqMap, codesMap);
        
        report.append("--- Compression Analysis ---\n");
        report.append("Distinct Symbols: ").append(freqMap.size()).append("\n");
        report.append("Shannon Entropy: ").append(String.format("%.4f bits/symbol", entropy)).append("\n");
        report.append("Average Code Length: ").append(String.format("%.4f bits/symbol", avgCodeLength)).append("\n");
        report.append("Coding Efficiency: ").append(String.format("%.2f%%", efficiency)).append("\n\n");
        
        // Get top symbols by frequency
        CustomArrayList<CodeAnalysis> analysisEntries = getCodesAnalysis(compressionResult);
        int maxEntries = Math.min(10, analysisEntries.size()); // Show top 10 or all if fewer
        
        report.append("--- Most Common Symbols ---\n");
        for (int i = 0; i < maxEntries; i++) {
            CodeAnalysis entry = analysisEntries.get(i);
            report.append(String.format("%2d. %s\n", i + 1, entry));
        }
        
        if (analysisEntries.size() > maxEntries) {
            report.append("... and ").append(analysisEntries.size() - maxEntries).append(" more\n");
        }
        
        return report.toString();
    }
} 
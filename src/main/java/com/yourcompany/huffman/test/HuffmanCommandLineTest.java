package com.yourcompany.huffman.test;

import com.yourcompany.huffman.core.HuffmanCoding;
import com.yourcompany.huffman.core.HuffmanNode;
import com.yourcompany.huffman.util.CustomHashMap;
import com.yourcompany.huffman.util.FileUtils;
import com.yourcompany.huffman.util.CompressionAnalyzer;
import com.yourcompany.huffman.util.LogUtils;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Command-line test for the Huffman compression algorithm.
 * Demonstrates the use of custom data structures in the Huffman coding process.
 */
public class HuffmanCommandLineTest {

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java com.yourcompany.huffman.test.HuffmanCommandLineTest <file_to_compress>");
            System.out.println("       java com.yourcompany.huffman.test.HuffmanCommandLineTest -d <file_to_decompress>");
            return;
        }

        boolean decompressMode = args[0].equals("-d");
        String inputFilePath;
        
        if (decompressMode) {
            if (args.length < 2) {
                System.out.println("Error: Missing file to decompress.");
                return;
            }
            inputFilePath = args[1];
        } else {
            inputFilePath = args[0];
        }

        // Create a test file if none exists
        if (!new File(inputFilePath).exists()) {
            System.out.println("File not found: " + inputFilePath);
            System.out.println("Creating a test file for demonstration...");
            try {
                createTestFile("test_input.txt");
                inputFilePath = "test_input.txt";
                System.out.println("Test file created: " + inputFilePath);
            } catch (IOException e) {
                System.err.println("Error creating test file: " + e.getMessage());
                return;
            }
        }

        try {
            if (decompressMode) {
                // Decompress file
                String outputFilePath = inputFilePath + ".decompressed";
                System.out.println("Decompressing file: " + inputFilePath + " -> " + outputFilePath);
                long startTime = System.currentTimeMillis();
                
                HuffmanCoding.decompressFile(inputFilePath, outputFilePath);
                
                long endTime = System.currentTimeMillis();
                File inputFile = new File(inputFilePath);
                File outputFile = new File(outputFilePath);
                
                System.out.println("\nDecompression completed successfully!");
                System.out.println("Compressed size: " + FileUtils.formatFileSize(inputFile.length()));
                System.out.println("Decompressed size: " + FileUtils.formatFileSize(outputFile.length()));
                System.out.println("Time taken: " + (endTime - startTime) + " ms");
                
            } else {
                // Compress file
                String outputFilePath = inputFilePath + ".huf";
                System.out.println("Compressing file: " + inputFilePath + " -> " + outputFilePath);
                
                // =========== 1. Build Frequency Map ===========
                System.out.println("\nBuilding frequency map...");
                long startTime = System.currentTimeMillis();
                
                Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(inputFilePath);
                
                System.out.println("Frequency map built. Found " + frequencyMap.size() + " unique bytes.");
                
                // =========== 2. Build Huffman Tree ===========
                System.out.println("\nBuilding Huffman tree...");
                
                HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
                
                System.out.println("Huffman tree built successfully.");
                
                // =========== 3. Generate Huffman Codes ===========
                System.out.println("\nGenerating Huffman codes...");
                
                Map<Byte, String> codesMap = HuffmanCoding.generateCodes(root);
                
                System.out.println("Huffman codes generated: " + codesMap.size() + " codes");
                printSampleCodes(codesMap, 10);
                
                // =========== 4. Compress File ===========
                System.out.println("\nCompressing file...");
                
                HuffmanCoding.compressFile(inputFilePath, outputFilePath, codesMap, frequencyMap);
                
                long endTime = System.currentTimeMillis();
                
                // =========== 5. Report Results ===========
                File inputFile = new File(inputFilePath);
                File outputFile = new File(outputFilePath);
                
                double ratio = (double) outputFile.length() / inputFile.length();
                double spaceSaving = (1 - ratio) * 100;
                
                System.out.println("\nCompression completed successfully!");
                System.out.println("Original size: " + FileUtils.formatFileSize(inputFile.length()));
                System.out.println("Compressed size: " + FileUtils.formatFileSize(outputFile.length()));
                System.out.println("Compression ratio: " + String.format("%.4f", ratio));
                System.out.println("Space saving: " + String.format("%.2f%%", spaceSaving));
                System.out.println("Time taken: " + (endTime - startTime) + " ms");
                
                // Calculate and display theoretical limits
                double entropy = CompressionAnalyzer.calculateEntropy(frequencyMap);
                double avgCodeLength = CompressionAnalyzer.calculateAverageCodeLength(frequencyMap, codesMap);
                double efficiency = CompressionAnalyzer.calculateEfficiency(frequencyMap, codesMap);
                
                System.out.println("\nTheoretical Analysis:");
                System.out.println("Shannon Entropy: " + String.format("%.4f bits/symbol", entropy));
                System.out.println("Average Code Length: " + String.format("%.4f bits/symbol", avgCodeLength));
                System.out.println("Coding Efficiency: " + String.format("%.2f%%", efficiency));
            }
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Prints a sample of the Huffman codes for display purposes.
     * 
     * @param codesMap The map of Huffman codes
     * @param maxCodes Maximum number of codes to display
     */
    private static void printSampleCodes(Map<Byte, String> codesMap, int maxCodes) {
        int count = 0;
        System.out.println("\nSample Huffman codes:");
        for (Map.Entry<Byte, String> entry : codesMap.entrySet()) {
            byte b = entry.getKey();
            String code = entry.getValue();
            
            // Format the byte for display
            String byteStr;
            if (b >= 32 && b <= 126) { // printable ASCII
                byteStr = String.format("'%c' (%d)", (char) b, b & 0xFF);
            } else {
                byteStr = String.format("0x%02X (%d)", b & 0xFF, b & 0xFF);
            }
            
            System.out.println(byteStr + ": " + code);
            
            if (++count >= maxCodes) {
                System.out.println("... and " + (codesMap.size() - maxCodes) + " more");
                break;
            }
        }
    }
    
    /**
     * Creates a test file with various patterns for compression testing.
     * 
     * @param filePath The path to create the test file
     * @throws IOException If an I/O error occurs
     */
    private static void createTestFile(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();
        
        // Add some English text with repetitions
        content.append("This is a test file for Huffman compression. ");
        content.append("The Huffman coding algorithm is a variable-length prefix code commonly used for lossless data compression. ");
        content.append("The algorithm assigns shorter codes to the more frequent symbols, resulting in shorter encoded messages. ");
        
        // Repeat the text to create patterns for better compression
        content.append(content.toString());
        content.append(content.toString());
        
        // Add some binary data patterns
        for (int i = 0; i < 256; i++) {
            content.append((char) i);
        }
        
        // Add repeated sequences
        content.append("AAAAAAABBBBBBBCCCCCC");
        content.append("AAAAAAABBBBBBBCCCCCC");
        
        // Write to file
        java.nio.file.Files.write(java.nio.file.Paths.get(filePath), content.toString().getBytes());
    }
} 
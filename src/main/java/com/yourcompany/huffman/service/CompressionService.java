package com.yourcompany.huffman.service;

import com.yourcompany.huffman.core.HuffmanCoding;
import com.yourcompany.huffman.core.HuffmanNode;
import com.yourcompany.huffman.io.BitInputStream;
import com.yourcompany.huffman.io.BitOutputStream;
import com.yourcompany.huffman.model.CompressionResult;
import com.yourcompany.huffman.model.DecompressionResult;
import com.yourcompany.huffman.model.HeaderInfo;
import com.yourcompany.huffman.util.BitUtils;
import com.yourcompany.huffman.util.FileUtils;
import com.yourcompany.huffman.util.LogUtils;
import com.yourcompany.huffman.util.PerformanceUtils;
import com.yourcompany.huffman.util.ValidationUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Service class that handles all compression and decompression operations,
 * separate from the GUI logic.
 */
public class CompressionService {

    private static final String COMPRESS_TIMER = "compress";
    private static final String DECOMPRESS_TIMER = "decompress";
    
    /**
     * Compresses a file using Huffman coding algorithm.
     * 
     * @param inputPath Path to the input file to compress
     * @param outputPath Path where the compressed file will be saved
     * @param progressCallback Callback to update progress (value between 0.0 and 1.0)
     * @param statusCallback Callback to update status messages
     * @return CompressionResult containing statistics and frequency map
     * @throws IOException If an I/O error occurs
     */
    public CompressionResult compressFile(String inputPath, String outputPath, 
                                          ProgressCallback progressCallback,
                                          StatusCallback statusCallback) throws IOException {
        
        // Validate input file
        ValidationUtils.validateFileReadable(inputPath, "Input file error");
        
        // Validate parent directory of output file
        ValidationUtils.validateParentDirWritable(outputPath, "Output directory error");
        
        // Start performance timer
        PerformanceUtils.startTimer(COMPRESS_TIMER);
        
        File inputFile = new File(inputPath);
        long originalFileSize = inputFile.length();
        
        LogUtils.info("Starting compression of " + inputFile.getName() + 
                " (" + FileUtils.formatFileSize(originalFileSize) + ")");
        
        // Update status
        if (statusCallback != null) {
            statusCallback.updateStatus("Building frequency map...");
        }
        
        // --- Step 1: Freq Map ---
        Map<Byte, Integer> freqMap = HuffmanCoding.buildFrequencyMap(inputPath);
        if (progressCallback != null) {
            progressCallback.updateProgress(0.1);
        }
        
        // Empty File Check
        if (freqMap.isEmpty() || originalFileSize == 0) {
            LogUtils.info("Input file is empty. Creating empty header.");
            
            if (statusCallback != null) {
                statusCallback.updateStatus("Input file is empty. Creating empty header.");
            }
            HuffmanCoding.compressFile(inputPath, outputPath, null, freqMap);
            
            if (progressCallback != null) {
                progressCallback.updateProgress(1.0);
            }
            
            long endTime = PerformanceUtils.stopTimer(COMPRESS_TIMER);
            
            return new CompressionResult(
                inputFile.getName(),
                new File(outputPath).getName(),
                0,
                0,
                0,
                endTime,
                freqMap,
                new HeaderInfo((byte)0, 0, "", 0)
            );
        }
        
        // --- Step 2: Tree & Codes ---
        if (statusCallback != null) {
            statusCallback.updateStatus("Building Huffman tree and generating codes...");
        }
        LogUtils.info("Building Huffman tree...");
        
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(freqMap);
        Map<Byte, String> codesMap = HuffmanCoding.generateCodes(root);
        
        LogUtils.debug("Generated " + codesMap.size() + " Huffman codes");
        
        if (progressCallback != null) {
            progressCallback.updateProgress(0.2);
        }
        
        // --- Step 3: Prepare Header & Data Bytes ---
        if (statusCallback != null) {
            statusCallback.updateStatus("Encoding data and preparing header...");
        }
        
        String extension = FileUtils.getFileExtension(inputPath);
        byte[] extensionBytes = extension.getBytes(StandardCharsets.UTF_8);
        byte[] encodedDataBytes;
        byte paddingBits;
        
        try (ByteArrayOutputStream dataBaos = new ByteArrayOutputStream();
             BitOutputStream tempBos = new BitOutputStream(dataBaos);
             FileInputStream fis = new FileInputStream(inputFile)) {
            
            long totalBytesRead = 0;
            long fileLength = inputFile.length();
            byte[] buffer = new byte[8192]; // Read in chunks
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                for (int i = 0; i < bytesRead; i++) {
                    String code = codesMap.get(buffer[i]);
                    if (code == null) throw new IOException("Code not found for byte!");
                    tempBos.writeCode(code);
                }
                
                totalBytesRead += bytesRead;
                
                // Update progress based on file read (approx 60% of total work)
                if (progressCallback != null) {
                    double progress = 0.2 + (totalBytesRead / (double) fileLength * 0.6);
                    progressCallback.updateProgress(progress);
                }
                
                if (statusCallback != null) {
                    statusCallback.updateStatus(
                        String.format("Encoding data... (%.0f%%)", 
                                    (totalBytesRead / (double) fileLength * 100))
                    );
                }
            }
            
            long totalBits = tempBos.getTotalBitsWritten();
            tempBos.close();
            encodedDataBytes = dataBaos.toByteArray();
            paddingBits = BitUtils.calculatePaddingBits(totalBits);
            
            LogUtils.debug("Data encoded with " + totalBits + " bits, padding: " + paddingBits);
        }
        
        byte[] headerBytes;
        try (ByteArrayOutputStream headerBaos = new ByteArrayOutputStream();
             DataOutputStream headerDos = new DataOutputStream(headerBaos);
             ObjectOutputStream headerOos = new ObjectOutputStream(headerBaos)) {
             
            headerDos.writeByte(paddingBits);
            headerDos.writeLong(originalFileSize);
            headerDos.writeInt(extensionBytes.length);
            headerDos.write(extensionBytes);
            headerDos.flush();
            headerOos.writeObject(new HashMap<>(freqMap));
            headerOos.flush();
            headerBytes = headerBaos.toByteArray();
            
            LogUtils.debug("Created header (" + headerBytes.length + " bytes)");
        }
        
        if (progressCallback != null) {
            progressCallback.updateProgress(0.85);
        }
        
        // --- Step 4: File Writing ---
        if (statusCallback != null) {
            statusCallback.updateStatus("Writing compressed file...");
        }
        
        try (FileOutputStream fos = new FileOutputStream(outputPath);
             DataOutputStream finalDos = new DataOutputStream(fos)) {
             
            finalDos.writeInt(headerBytes.length); // Write header size
            finalDos.write(headerBytes);          // Write header bytes
            
            // Write encoded data in chunks with progress update
            try (ByteArrayInputStream dataBis = new ByteArrayInputStream(encodedDataBytes)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                long totalBytesWritten = 0;
                long dataLength = encodedDataBytes.length;
                
                if (statusCallback != null) {
                    statusCallback.updateStatus("Writing data... (0%)");
                }
                
                while ((bytesRead = dataBis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesRead);
                    totalBytesWritten += bytesRead;
                    
                    // Update progress: Header write approx 5%, Data write is remaining 15%
                    if (progressCallback != null) {
                        double progress = 0.85 + (totalBytesWritten / (double) dataLength * 0.15);
                        progressCallback.updateProgress(progress);
                    }
                    
                    if (statusCallback != null) {
                        statusCallback.updateStatus(
                            String.format("Writing data... (%.0f%%)", 
                                        (totalBytesWritten / (double) dataLength * 100))
                        );
                    }
                }
            }
        }
        
        if (progressCallback != null) {
            progressCallback.updateProgress(1.0);
        }
        
        long endTime = PerformanceUtils.stopTimer(COMPRESS_TIMER);
        long compressedSize = new File(outputPath).length();
        
        double ratio = PerformanceUtils.calculateCompressionRatio(originalFileSize, compressedSize);
        double spaceSavings = PerformanceUtils.calculateSpaceSaving(originalFileSize, compressedSize);
        
        LogUtils.info(String.format(
            "Compression complete: %s -> %s (%.2f%% space saving) in %s",
            FileUtils.formatFileSize(originalFileSize),
            FileUtils.formatFileSize(compressedSize),
            spaceSavings,
            PerformanceUtils.formatDuration(endTime)));
        
        // Create header info for result
        HeaderInfo headerInfo = new HeaderInfo(
            paddingBits,
            originalFileSize,
            extension,
            headerBytes.length
        );
        
        // Return result with statistics
        return new CompressionResult(
            inputFile.getName(),
            new File(outputPath).getName(),
            originalFileSize,
            compressedSize,
            ratio,
            endTime,
            freqMap,
            headerInfo
        );
    }
    
    /**
     * Decompresses a Huffman-compressed file.
     * 
     * @param inputPath Path to the compressed file
     * @param outputPath Path where the decompressed file will be saved
     * @param progressCallback Callback to update progress (value between 0.0 and 1.0)
     * @param statusCallback Callback to update status messages
     * @return DecompressionResult containing statistics
     * @throws IOException If an I/O error occurs
     * @throws ClassNotFoundException If the frequency map cannot be deserialized
     */
    public DecompressionResult decompressFile(String inputPath, String outputPath,
                                           ProgressCallback progressCallback,
                                           StatusCallback statusCallback) 
                                           throws IOException, ClassNotFoundException {
        
        // Validate input file
        ValidationUtils.validateFileReadable(inputPath, "Compressed file error");
        
        // Validate parent directory of output file
        ValidationUtils.validateParentDirWritable(outputPath, "Output directory error");
        
        // Start performance timer
        PerformanceUtils.startTimer(DECOMPRESS_TIMER);
        
        File inputFile = new File(inputPath);
        long compressedSize = inputFile.length();
        
        LogUtils.info("Starting decompression of " + inputFile.getName() + 
                " (" + FileUtils.formatFileSize(compressedSize) + ")");
        
        long decompressedSize = 0;
        
        if (statusCallback != null) {
            statusCallback.updateStatus("Reading header...");
        }
        
        if (progressCallback != null) {
            progressCallback.updateProgress(0.05);
        }
        
        // Use one main try-with-resources for the FileInputStream
        try (FileInputStream fis = new FileInputStream(inputPath)) {
            
            // --- Header Reading ---
            byte paddingBits;
            long originalSize;
            String originalExtension;
            Map<Byte, Integer> frequencyMap;
            
            // Read header size directly using a DataInputStream wrapper
            DataInputStream sizeReader = new DataInputStream(fis);
            int headerSize = sizeReader.readInt();
            
            LogUtils.debug("Header size: " + headerSize + " bytes");
            
            // Now read the header bytes directly from fis
            if (headerSize < 0) throw new IOException("Invalid header size: " + headerSize);
            // +4 because headerSize itself was read
            if (inputFile.length() < 4 + headerSize) throw new IOException("File too small for header size");
            byte[] headerBytes = new byte[headerSize];
            int totalHeaderBytesRead = 0;
            while(totalHeaderBytesRead < headerSize) {
                int bytesRead = fis.read(headerBytes, totalHeaderBytesRead, headerSize - totalHeaderBytesRead);
                if (bytesRead == -1) throw new IOException("Unexpected end of file while reading header bytes.");
                totalHeaderBytesRead += bytesRead;
            }
            
            if (progressCallback != null) {
                progressCallback.updateProgress(0.1);
            }
            
            // Parse the header bytes using a separate stream
            try (ByteArrayInputStream bais = new ByteArrayInputStream(headerBytes);
                 DataInputStream headerDis = new DataInputStream(bais);
                 ObjectInputStream headerOis = new ObjectInputStream(bais)) {
                
                paddingBits = headerDis.readByte();
                originalSize = headerDis.readLong();
                int extLen = headerDis.readInt();
                if (extLen < 0) throw new IOException("Invalid extension length: " + extLen);
                byte[] extBytes = new byte[extLen];
                int extRead = headerDis.read(extBytes);
                if (extRead < extLen) throw new IOException("Could not read full extension");
                originalExtension = new String(extBytes, StandardCharsets.UTF_8);
                @SuppressWarnings("unchecked")
                Map<Byte, Integer> tempMap = (Map<Byte, Integer>) headerOis.readObject();
                frequencyMap = tempMap;
                
                LogUtils.debug(String.format(
                    "Header parsed: originalSize=%d, paddingBits=%d, extension=%s, freqMapSize=%d",
                    originalSize, paddingBits, originalExtension, frequencyMap.size()));
            }
            
            if (progressCallback != null) {
                progressCallback.updateProgress(0.2);
            }
            
            // --- Decompression ---
            if (statusCallback != null) {
                statusCallback.updateStatus("Decompressing data...");
            }
            
            File outputFile = new File(outputPath);
            
            if (originalSize == 0) {
                try (FileOutputStream fos = new FileOutputStream(outputFile)) { /* create empty file */ }
                decompressedSize = 0;
                LogUtils.info("Original file was empty, creating empty output file.");
                
                if (progressCallback != null) {
                    progressCallback.updateProgress(1.0);
                }
                
                if (statusCallback != null) {
                    statusCallback.updateStatus("Original file was empty.");
                }
            } else {
                // Validate frequency map before building tree
                ValidationUtils.validateFrequencyMap(frequencyMap, "Frequency map error");
                
                HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
                if (root == null) throw new IOException("Failed to rebuild Huffman tree.");
                
                LogUtils.debug("Huffman tree rebuilt successfully");
                
                if (progressCallback != null) {
                    progressCallback.updateProgress(0.3);
                }
                
                // Use BitInputStream wrapping the *still open* fis
                try (BitInputStream bis = new BitInputStream(fis);
                     FileOutputStream fos = new FileOutputStream(outputFile)) {
                    
                    HuffmanNode currentNode = root;
                    long bytesWritten = 0;
                    
                    while (bytesWritten < originalSize) {
                        int bit = bis.readBit();
                        if (bit == -1) {
                            if (bytesWritten == originalSize) break; // Expected end
                            throw new IOException("Unexpected end of data stream.");
                        }
                        
                        currentNode = (bit == 0) ? currentNode.left : currentNode.right;
                        
                        if (currentNode == null) throw new IOException("Invalid path in Huffman tree.");
                        
                        if (currentNode.isLeaf()) {
                            if (currentNode.data == null) throw new IOException("Reached null data leaf.");
                            fos.write(currentNode.data);
                            bytesWritten++;
                            currentNode = root;
                            
                            // Scale progress from 30% to 95% based on decompression
                            if (progressCallback != null) {
                                double progressValue = 0.3 + (0.65 * bytesWritten / originalSize);
                                progressCallback.updateProgress(progressValue);
                            }
                            
                            if (bytesWritten % 10000 == 0 || bytesWritten == originalSize) {
                                if (statusCallback != null) {
                                    statusCallback.updateStatus(
                                        String.format("Decompressing... (%.0f%%)", 
                                                    ((double)bytesWritten / originalSize * 100))
                                    );
                                }
                            }
                        }
                    }
                    
                    decompressedSize = bytesWritten;
                    LogUtils.debug("Decompression completed. Bytes written: " + decompressedSize);
                }
            }
        }
        
        if (progressCallback != null) {
            progressCallback.updateProgress(0.95);
        }
        
        if (statusCallback != null) {
            statusCallback.updateStatus("Finalizing decompression...");
        }
        
        if (progressCallback != null) {
            progressCallback.updateProgress(1.0);
        }
        
        long endTime = PerformanceUtils.stopTimer(DECOMPRESS_TIMER);
        
        LogUtils.info(String.format(
            "Decompression complete: %s -> %s in %s",
            FileUtils.formatFileSize(compressedSize),
            FileUtils.formatFileSize(decompressedSize),
            PerformanceUtils.formatDuration(endTime)));
        
        // Return result with statistics
        return new DecompressionResult(
            inputFile.getName(),
            new File(outputPath).getName(),
            compressedSize,
            decompressedSize,
            endTime
        );
    }
    
    /**
     * Callback interface for progress updates.
     */
    public interface ProgressCallback {
        void updateProgress(double progress);
    }
    
    /**
     * Callback interface for status message updates.
     */
    public interface StatusCallback {
        void updateStatus(String message);
    }
} 
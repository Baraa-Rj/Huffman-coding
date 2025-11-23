package com.yourcompany.huffman.core;

import com.yourcompany.huffman.io.BitInputStream;
import com.yourcompany.huffman.io.BitOutputStream;
import com.yourcompany.huffman.util.MinHeap;
import com.yourcompany.huffman.util.LogUtils;
import com.yourcompany.huffman.util.CustomHashMap;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.CRC32;
import java.nio.charset.StandardCharsets;

public class HuffmanCoding {

    /**
     * Reads the input file and counts the frequency of each byte.
     *
     * @param inputFilePath Path to the input file.
     * @return A map where keys are bytes and values are their frequencies.
     * @throws IOException If an I/O error occurs reading the file.
     */
    public static Map<Byte, Integer> buildFrequencyMap(String inputFilePath) throws IOException {
        CustomHashMap<Byte, Integer> frequencyMap = new CustomHashMap<>();
        try (FileInputStream fis = new FileInputStream(inputFilePath)) {
            int byteRead;
            while ((byteRead = fis.read()) != -1) {
                byte currentByte = (byte) byteRead;
                frequencyMap.put(currentByte, frequencyMap.getOrDefault(currentByte, 0) + 1);
            }
        }
        return frequencyMap;
    }

    /**
     * Builds the Huffman tree from the frequency map using a custom MinHeap.
     *
     * @param frequencyMap Map of byte frequencies.
     * @return The root node of the Huffman tree.
     */
    public static HuffmanNode buildHuffmanTree(Map<Byte, Integer> frequencyMap) {
        if (frequencyMap == null || frequencyMap.isEmpty()) {
            return null; // Handle empty or null map
        }

        // Create our custom MinHeap instead of Java's PriorityQueue
        MinHeap minHeap = new MinHeap();
        
        LogUtils.debug("Building Huffman tree with custom MinHeap for " + frequencyMap.size() + " symbols");

        // Create leaf nodes and add them to the min heap
        for (Map.Entry<Byte, Integer> entry : frequencyMap.entrySet()) {
            minHeap.insert(new HuffmanNode(entry.getKey(), entry.getValue()));
        }

        // Handle edge case: only one unique byte in the input
        if (minHeap.size() == 1) {
            HuffmanNode singleNode = minHeap.extractMin();
            // Create a dummy parent node
            LogUtils.debug("Single node case - creating dummy parent node");
            return new HuffmanNode(singleNode.frequency, singleNode, null);
        }

        // Build the tree by repeatedly combining the two nodes with lowest frequencies
        while (minHeap.size() > 1) {
            HuffmanNode left = minHeap.extractMin();
            HuffmanNode right = minHeap.extractMin();

            // Create internal node
            int sumFrequency = left.frequency + right.frequency;
            HuffmanNode parent = new HuffmanNode(sumFrequency, left, right);

            minHeap.insert(parent);
            
            LogUtils.debug("Created internal node with frequency " + sumFrequency);
        }

        // The remaining node is the root
        HuffmanNode root = minHeap.extractMin();
        LogUtils.debug("Huffman tree built successfully");
        return root;
    }

    /**
     * Generates the Huffman codes for each byte based on the Huffman tree.
     * Uses StringBuilder for efficient string building during tree traversal.
     *
     * @param root The root node of the Huffman tree.
     * @return A map where keys are bytes and values are their Huffman code strings.
     */
    public static Map<Byte, String> generateCodes(HuffmanNode root) {
        CustomHashMap<Byte, String> codesMap = new CustomHashMap<>();
        if (root != null) {
            generateCodesRecursive(root, new StringBuilder(), codesMap);
        }
        return codesMap;
    }

    /**
     * Recursive helper method to traverse the tree and generate codes.
     * Uses StringBuilder to avoid creating new String objects on each recursion,
     * improving performance for large trees.
     *
     * @param node        The current node in the tree.
     * @param currentCode The Huffman code built so far for this path (mutable).
     * @param codesMap    The map to store the generated codes.
     */
    private static void generateCodesRecursive(HuffmanNode node, StringBuilder currentCode, Map<Byte, String> codesMap) {
        if (node == null) {
            return;
        }

        // If it's a leaf node, store the code for its data
        if (node.isLeaf()) {
            // Handle the edge case of a tree with only one node (root's left child)
            if (currentCode.length() == 0 && node.data != null) {
                codesMap.put(node.data, "0");
            } else if (node.data != null) {
                codesMap.put(node.data, currentCode.toString());
            }
            return;
        }

        // Traverse left (append 0)
        currentCode.append('0');
        generateCodesRecursive(node.left, currentCode, codesMap);
        currentCode.deleteCharAt(currentCode.length() - 1); // Backtrack

        // Traverse right (append 1)
        currentCode.append('1');
        generateCodesRecursive(node.right, currentCode, codesMap);
        currentCode.deleteCharAt(currentCode.length() - 1); // Backtrack
    }

    /**
     * Compresses the input file using the generated Huffman codes and writes to the output file.
     * Header Format: [Padding][Size][ExtLen][ExtBytes][Map][Data]
     *
     * @param inputFilePath  Path to the input file.
     * @param outputFilePath Path to the output compressed file.
     * @param codesMap       Map of bytes to their Huffman codes.
     * @param frequencyMap   Map of byte frequencies (used for header).
     * @throws IOException If an I/O error occurs during reading or writing.
     */
    public static void compressFile(String inputFilePath, String outputFilePath,
                                    Map<Byte, String> codesMap, Map<Byte, Integer> frequencyMap)
            throws IOException {

        File inputFile = new File(inputFilePath);
        long originalFileSize = inputFile.length();
        String extension = getFileExtension(inputFilePath);
        byte[] extensionBytes = extension.getBytes(StandardCharsets.UTF_8);

        // --- Calculate CRC32 and Encode Data ---
        byte[] encodedDataBytes;
        byte paddingBits;
        long crc32Value = 0;

        if (originalFileSize == 0 || frequencyMap == null || frequencyMap.isEmpty()) {
            // Handle empty file case specifically for data encoding part
            encodedDataBytes = new byte[0];
            paddingBits = 0;
        } else {
            CRC32 crc32 = new CRC32();

            try (ByteArrayOutputStream dataBaos = new ByteArrayOutputStream();
                 BitOutputStream tempBos = new BitOutputStream(dataBaos);
                 FileInputStream fis = new FileInputStream(inputFile)) {

                int byteRead;
                while ((byteRead = fis.read()) != -1) {
                    byte currentByte = (byte) byteRead;

                    // Update CRC32 with original data
                    crc32.update(currentByte);

                    String code = codesMap.get(currentByte);
                    if (code != null) {
                        tempBos.writeCode(code);
                    } else {
                        // This case should be prevented by checking frequencyMap/codesMap emptiness earlier
                        throw new IOException("Internal Error: No Huffman code found for byte in non-empty file: " + String.format("0x%02X", currentByte));
                    }
                }
                long totalBits = tempBos.getTotalBitsWritten();
                tempBos.close(); // Flushes last byte with padding
                encodedDataBytes = dataBaos.toByteArray();
                paddingBits = (byte) ((8 - (totalBits % 8)) % 8);
                crc32Value = crc32.getValue();
            }
        }

        // --- Create Header Bytes ---
        byte[] headerBytes;
        try (ByteArrayOutputStream headerBaos = new ByteArrayOutputStream();
             DataOutputStream headerDos = new DataOutputStream(headerBaos)) {

            headerDos.writeByte(paddingBits);             // 1. Padding Bits
            headerDos.writeLong(originalFileSize);        // 2. Original Size
            headerDos.writeLong(crc32Value);              // 3. CRC32 Checksum
            headerDos.writeInt(extensionBytes.length);    // 4. Extension Length
            headerDos.write(extensionBytes);              // 5. Extension Bytes

            // Serialize frequency map to JSON (safer than ObjectOutputStream)
            // Convert our CustomHashMap to Java HashMap for JSON serialization
            HashMap<Byte, Integer> serializableMap = new HashMap<>();
            if (frequencyMap != null) {
                for (Map.Entry<Byte, Integer> entry : frequencyMap.entrySet()) {
                    serializableMap.put(entry.getKey(), entry.getValue());
                }
            }

            Gson gson = new Gson();
            String jsonMap = gson.toJson(serializableMap);
            byte[] jsonBytes = jsonMap.getBytes(StandardCharsets.UTF_8);

            headerDos.writeInt(jsonBytes.length);         // 6. JSON Length
            headerDos.write(jsonBytes);                   // 7. Frequency Map as JSON
            headerDos.flush();

            headerBytes = headerBaos.toByteArray();
        }

        // --- Write Final File: [HeaderSize][HeaderBytes][EncodedDataBytes] ---
        try (FileOutputStream fos = new FileOutputStream(outputFilePath);
             DataOutputStream finalDos = new DataOutputStream(fos)) {

            finalDos.writeInt(headerBytes.length); // Write header size
            finalDos.write(headerBytes);          // Write header bytes
            finalDos.write(encodedDataBytes);     // Write encoded data bytes
        }

        // Status message update if needed (e.g., if called from GUI)
         if (originalFileSize == 0) {
             System.err.println("Warning: Input file was empty. Compressed file created with header only.");
         }
    }

    /**
     * Helper method to get file extension.
     * @param filePath Path to the file.
     * @return File extension (including the dot), or empty string if no extension.
     */
    private static String getFileExtension(String filePath) {
        String fileName = new File(filePath).getName();
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex);
        } else {
            return ""; // No extension or dot is the first/last character
        }
    }

    /**
     * Decompresses the input file (previously compressed by compressFile) and writes to the output file.
     *
     * @param inputFilePath  Path to the compressed input file.
     * @param outputFilePath Path to the output decompressed file.
     * @throws IOException            If an I/O error occurs during reading or writing.
     * @throws ClassNotFoundException If the frequency map cannot be deserialized.
     */
    public static void decompressFile(String inputFilePath, String outputFilePath)
            throws IOException, ClassNotFoundException {

        File inputFile = new File(inputFilePath);
        if (!inputFile.exists()) {
            throw new FileNotFoundException("Compressed file not found: " + inputFilePath);
        }
        // Minimum size: 4 bytes for header size
        if (inputFile.length() < 4) {
             throw new IOException("Compressed file is too small to contain header size.");
        }

        byte paddingBits;
        long originalSize;
        long expectedCrc32;
        String originalExtension;
        Map<Byte, Integer> frequencyMap;

        try (FileInputStream fis = new FileInputStream(inputFile);
             DataInputStream mainDis = new DataInputStream(fis)) {

            // 1. Read Header Size
            int headerSize = mainDis.readInt();
            if (headerSize < 0) {
                 throw new IOException("Invalid header size in file: " + headerSize);
            }
            if (inputFile.length() < 4 + headerSize) {
                 throw new IOException("File is too small for declared header size (" + headerSize + ")");
            }

            // 2. Read Header Bytes
            byte[] headerBytes = new byte[headerSize];
            int headerBytesRead = mainDis.read(headerBytes);
            if (headerBytesRead < headerSize) {
                throw new IOException("Could not read complete header from file.");
            }

            // 3. Parse Header from Header Bytes
            try (ByteArrayInputStream bais = new ByteArrayInputStream(headerBytes);
                 DataInputStream headerDis = new DataInputStream(bais)) {

                 paddingBits = headerDis.readByte();
                 originalSize = headerDis.readLong();
                 expectedCrc32 = headerDis.readLong();
                 int extLen = headerDis.readInt();
                 if (extLen < 0) throw new IOException("Invalid extension length in header: " + extLen);
                 byte[] extBytes = new byte[extLen];
                 int extBytesRead = headerDis.read(extBytes);
                 if (extBytesRead < extLen) throw new IOException("Could not read full extension from header bytes.");
                 originalExtension = new String(extBytes, StandardCharsets.UTF_8);

                 // Read the frequency map from JSON (safer than ObjectInputStream)
                 int jsonLen = headerDis.readInt();
                 if (jsonLen < 0) throw new IOException("Invalid JSON length in header: " + jsonLen);
                 byte[] jsonBytes = new byte[jsonLen];
                 int jsonBytesRead = headerDis.read(jsonBytes);
                 if (jsonBytesRead < jsonLen) throw new IOException("Could not read full JSON from header bytes.");

                 String jsonMap = new String(jsonBytes, StandardCharsets.UTF_8);
                 Gson gson = new Gson();
                 Type type = new TypeToken<HashMap<Byte, Integer>>(){}.getType();
                 Map<Byte, Integer> tempMap = gson.fromJson(jsonMap, type);

                 // Convert to our CustomHashMap
                 frequencyMap = new CustomHashMap<>();
                 if (tempMap != null) {
                     for (Map.Entry<Byte, Integer> entry : tempMap.entrySet()) {
                         ((CustomHashMap<Byte, Integer>)frequencyMap).put(entry.getKey(), entry.getValue());
                     }
                 }

            } catch (Exception e) {
                 throw new IOException("Error parsing header data.", e);
            }

            // --- Decompression Logic starts here, using the main FileInputStream (fis) ---
            // The main FileInputStream (fis) is now positioned right after the header bytes

            // Handle case where original file was empty
            if (originalSize == 0) {
                 if (!frequencyMap.isEmpty()) {
                     System.err.println("Warning: Original size is 0, but frequency map is not empty.");
                 }
                 try (FileOutputStream fos = new FileOutputStream(outputFilePath)) { /* ensure empty file */ }
                 System.out.println("Original file size was 0. Created empty output file.");
                 return;
            }
            
            // Rebuild Huffman Tree using our custom MinHeap
            HuffmanNode root = buildHuffmanTree(frequencyMap);
            if (root == null) {
                 throw new IOException("Failed to rebuild Huffman tree (frequency map might be empty despite non-zero size).");
            }

            // Read Encoded Data and Decode using BitInputStream on the main FIS
             // Also calculate CRC32 of decompressed data for integrity verification
             CRC32 crc32 = new CRC32();
             try (BitInputStream bis = new BitInputStream(fis); // Reads from fis, which is after the header
                  FileOutputStream fos = new FileOutputStream(outputFilePath)) {

                HuffmanNode currentNode = root;
                long bytesWritten = 0;

                while (bytesWritten < originalSize) {
                    int bit = bis.readBit();
                    if (bit == -1) {
                        if (bytesWritten == originalSize) break;
                        throw new IOException("Unexpected end of compressed data stream. Expected " + originalSize + " bytes, decoded " + bytesWritten);
                    }

                    if (bit == 0) currentNode = currentNode.left; else currentNode = currentNode.right;

                    if (currentNode == null) {
                        throw new IOException("Decoding error: Invalid path encountered in Huffman tree (null node reached).");
                    }

                    if (currentNode.isLeaf()) {
                         if (currentNode.data != null) {
                            byte decodedByte = currentNode.data;
                            fos.write(decodedByte);
                            crc32.update(decodedByte); // Update CRC32 with decompressed data
                         } else {
                             throw new IOException("Decoding error: Reached leaf node with null data.");
                         }
                        bytesWritten++;
                        currentNode = root; // Go back to the root
                    }
                } // End while loop

                if (bytesWritten != originalSize) {
                    System.err.println("Warning: Decoded byte count (" + bytesWritten + ") does not match expected original size (" + originalSize + "). Output may be incorrect.");
                }

             } // Closes bis and fos

             // Verify CRC32 checksum for data integrity
             long actualCrc32 = crc32.getValue();
             if (actualCrc32 != expectedCrc32) {
                 throw new IOException("Data integrity check failed! CRC32 mismatch. Expected: " +
                     expectedCrc32 + ", Actual: " + actualCrc32 + ". The decompressed file may be corrupted.");
             }

             LogUtils.info("Data integrity verified. CRC32 checksum matches.");
        } // Closes main fis and mainDis
    } // End decompressFile

} // End HuffmanCoding class
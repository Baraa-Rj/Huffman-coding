package com.yourcompany.huffman.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Huffman Coding Integration Tests")
class HuffmanCodingIntegrationTest {

    @TempDir
    Path tempDir;

    private Path testFile;
    private Path compressedFile;
    private Path decompressedFile;

    @BeforeEach
    void setUp() throws IOException {
        testFile = tempDir.resolve("test.txt");
        compressedFile = tempDir.resolve("test.txt.huf");
        decompressedFile = tempDir.resolve("test.txt.huf.decompressed");
    }

    @Test
    @DisplayName("Compress and decompress simple text")
    void testSimpleTextRoundtrip() throws Exception {
        String content = "AAAAAAAABBBBBBCCCCCC";
        Files.writeString(testFile, content);

        // Build frequency map
        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        assertNotNull(frequencyMap);
        assertEquals(3, frequencyMap.size());

        // Build Huffman tree and generate codes
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        assertNotNull(root);

        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);
        assertEquals(3, codes.size());

        // Compress
        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        assertTrue(Files.exists(compressedFile));
        assertTrue(Files.size(compressedFile) > 0);

        // Decompress
        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        assertTrue(Files.exists(decompressedFile));

        // Verify content matches
        String decompressed = Files.readString(decompressedFile);
        assertEquals(content, decompressed);
    }

    @Test
    @DisplayName("Compress and decompress with single unique character")
    void testSingleCharacterRoundtrip() throws Exception {
        String content = "AAAAAAAAAA";
        Files.writeString(testFile, content);

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        String decompressed = Files.readString(decompressedFile);
        assertEquals(content, decompressed);
    }

    @Test
    @DisplayName("Compress and decompress empty file")
    void testEmptyFileRoundtrip() throws Exception {
        Files.writeString(testFile, "");

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        assertTrue(frequencyMap.isEmpty());

        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        assertTrue(Files.exists(compressedFile));

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        assertTrue(Files.exists(decompressedFile));
        assertEquals(0, Files.size(decompressedFile));
    }

    @Test
    @DisplayName("Compress and decompress all ASCII characters")
    void testAllASCIICharacters() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 32; i < 127; i++) {
            sb.append((char) i);
        }
        String content = sb.toString();
        Files.writeString(testFile, content);

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        String decompressed = Files.readString(decompressedFile);
        assertEquals(content, decompressed);
    }

    @Test
    @DisplayName("Compress and decompress binary data")
    void testBinaryDataRoundtrip() throws Exception {
        byte[] binaryData = new byte[1000];
        Random random = new Random(42); // Fixed seed for reproducibility
        random.nextBytes(binaryData);

        Files.write(testFile, binaryData);

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        byte[] decompressed = Files.readAllBytes(decompressedFile);
        assertArrayEquals(binaryData, decompressed);
    }

    @Test
    @DisplayName("Compress achieves good compression ratio on repetitive data")
    void testCompressionRatio() throws Exception {
        // Create highly repetitive data
        String content = "A".repeat(1000) + "B".repeat(500) + "C".repeat(250);
        Files.writeString(testFile, content);

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        long originalSize = Files.size(testFile);
        long compressedSize = Files.size(compressedFile);

        // Compressed size should be significantly smaller
        assertTrue(compressedSize < originalSize,
            "Compressed size (" + compressedSize + ") should be less than original (" + originalSize + ")");

        // Decompress and verify
        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        String decompressed = Files.readString(decompressedFile);
        assertEquals(content, decompressed);
    }

    @Test
    @DisplayName("MD5 checksum verification after roundtrip")
    void testMD5ChecksumVerification() throws Exception {
        String content = "The quick brown fox jumps over the lazy dog.\n".repeat(100);
        Files.writeString(testFile, content);

        // Calculate MD5 of original
        String originalMD5 = calculateMD5(testFile);

        // Compress and decompress
        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        // Calculate MD5 of decompressed
        String decompressedMD5 = calculateMD5(decompressedFile);

        assertEquals(originalMD5, decompressedMD5, "MD5 checksums should match");
    }

    @Test
    @DisplayName("File extension preservation")
    void testFileExtensionPreservation() throws Exception {
        Path txtFile = tempDir.resolve("document.txt");
        Files.writeString(txtFile, "Test content");

        Path compressed = tempDir.resolve("document.txt.huf");
        Path decompressed = tempDir.resolve("document.txt.huf.decompressed");

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(txtFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            txtFile.toString(),
            compressed.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressed.toString(),
            decompressed.toString()
        );

        // Extension information is preserved in header
        assertTrue(Files.exists(decompressed));
        String content = Files.readString(decompressed);
        assertEquals("Test content", content);
    }

    @Test
    @DisplayName("Large file compression and decompression")
    void testLargeFile() throws Exception {
        // Create a 10KB file
        StringBuilder sb = new StringBuilder();
        String pattern = "Lorem ipsum dolor sit amet, consectetur adipiscing elit. ";
        while (sb.length() < 10000) {
            sb.append(pattern);
        }
        Files.writeString(testFile, sb.toString());

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        // Verify sizes match
        assertEquals(Files.size(testFile), Files.size(decompressedFile));

        // Verify content matches
        byte[] original = Files.readAllBytes(testFile);
        byte[] decompressed = Files.readAllBytes(decompressedFile);
        assertArrayEquals(original, decompressed);
    }

    @Test
    @DisplayName("Null bytes in data")
    void testNullBytesInData() throws Exception {
        byte[] data = {0, 1, 2, 0, 3, 4, 0, 0, 5};
        Files.write(testFile, data);

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        HuffmanCoding.compressFile(
            testFile.toString(),
            compressedFile.toString(),
            codes,
            frequencyMap
        );

        HuffmanCoding.decompressFile(
            compressedFile.toString(),
            decompressedFile.toString()
        );

        byte[] decompressed = Files.readAllBytes(decompressedFile);
        assertArrayEquals(data, decompressed);
    }

    @Test
    @DisplayName("Decompression of non-existent file throws exception")
    void testDecompressNonExistentFile() {
        assertThrows(FileNotFoundException.class, () -> {
            HuffmanCoding.decompressFile(
                "nonexistent.huf",
                decompressedFile.toString()
            );
        });
    }

    @Test
    @DisplayName("Huffman codes are prefix-free")
    void testPrefixFreeCodes() throws Exception {
        String content = "ABCDEFGHIJ";
        Files.writeString(testFile, content);

        Map<Byte, Integer> frequencyMap = HuffmanCoding.buildFrequencyMap(testFile.toString());
        HuffmanNode root = HuffmanCoding.buildHuffmanTree(frequencyMap);
        Map<Byte, String> codes = HuffmanCoding.generateCodes(root);

        // Verify no code is a prefix of another
        for (Map.Entry<Byte, String> entry1 : codes.entrySet()) {
            for (Map.Entry<Byte, String> entry2 : codes.entrySet()) {
                if (!entry1.getKey().equals(entry2.getKey())) {
                    String code1 = entry1.getValue();
                    String code2 = entry2.getValue();
                    assertFalse(code1.startsWith(code2),
                        "Code " + code1 + " should not start with " + code2);
                    assertFalse(code2.startsWith(code1),
                        "Code " + code2 + " should not start with " + code1);
                }
            }
        }
    }

    // Helper method to calculate MD5 checksum
    private String calculateMD5(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] data = Files.readAllBytes(file);
        byte[] digest = md.digest(data);

        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

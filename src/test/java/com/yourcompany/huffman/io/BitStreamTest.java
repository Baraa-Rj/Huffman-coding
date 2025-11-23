package com.yourcompany.huffman.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BitInputStream and BitOutputStream Tests")
class BitStreamTest {

    @Test
    @DisplayName("Write and read single bit")
    void testSingleBit() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            bos.writeBit(1);
        }

        byte[] data = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(data);

        try (BitInputStream bis = new BitInputStream(bais)) {
            assertEquals(1, bis.readBit());
        }
    }

    @Test
    @DisplayName("Write and read multiple bits")
    void testMultipleBits() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            bos.writeBit(1);
            bos.writeBit(0);
            bos.writeBit(1);
            bos.writeBit(1);
            bos.writeBit(0);
            bos.writeBit(0);
            bos.writeBit(1);
            bos.writeBit(0);
        }

        byte[] data = baos.toByteArray();
        assertEquals(1, data.length);
        assertEquals((byte) 0b10110010, data[0]);

        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (BitInputStream bis = new BitInputStream(bais)) {
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());
            assertEquals(0, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());
        }
    }

    @Test
    @DisplayName("Write code string")
    void testWriteCode() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            bos.writeCode("101");
        }

        byte[] data = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(data);

        try (BitInputStream bis = new BitInputStream(bais)) {
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());
            assertEquals(1, bis.readBit());
        }
    }

    @Test
    @DisplayName("Padding with trailing zeros")
    void testPadding() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            bos.writeBit(1);
            bos.writeBit(0);
            bos.writeBit(1);
            // 3 bits written, should pad with 5 zeros to complete the byte
        }

        byte[] data = baos.toByteArray();
        assertEquals(1, data.length);
        // 10100000 = 0xA0 = 160
        assertEquals((byte) 0b10100000, data[0]);
    }

    @Test
    @DisplayName("Total bits written tracking")
    void testTotalBitsWritten() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            bos.writeBit(1);
            assertEquals(1, bos.getTotalBitsWritten());

            bos.writeBit(0);
            bos.writeBit(1);
            assertEquals(3, bos.getTotalBitsWritten());

            bos.writeCode("11010");
            assertEquals(8, bos.getTotalBitsWritten());
        }
    }

    @Test
    @DisplayName("Write and read multiple bytes")
    void testMultipleBytes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            // Write 16 bits (2 bytes)
            bos.writeCode("1010101011001100");
        }

        byte[] data = baos.toByteArray();
        assertEquals(2, data.length);

        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        try (BitInputStream bis = new BitInputStream(bais)) {
            for (int i = 0; i < 16; i++) {
                int expected = "1010101011001100".charAt(i) - '0';
                assertEquals(expected, bis.readBit());
            }
        }
    }

    @Test
    @DisplayName("Read beyond stream returns -1")
    void testReadBeyondStream() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            bos.writeBit(1);
            bos.writeBit(0);
        }

        byte[] data = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(data);

        try (BitInputStream bis = new BitInputStream(bais)) {
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());

            // Next 6 bits are padding
            for (int i = 0; i < 6; i++) {
                assertEquals(0, bis.readBit());
            }

            // Now we've read all 8 bits, next should be -1
            assertEquals(-1, bis.readBit());
        }
    }

    @Test
    @DisplayName("Empty stream")
    void testEmptyStream() throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(new byte[0]);

        try (BitInputStream bis = new BitInputStream(bais)) {
            assertEquals(-1, bis.readBit());
        }
    }

    @Test
    @DisplayName("Write invalid bit throws exception")
    void testInvalidBit() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            assertThrows(IllegalArgumentException.class, () -> bos.writeBit(2));
            assertThrows(IllegalArgumentException.class, () -> bos.writeBit(-1));
            assertThrows(IllegalArgumentException.class, () -> bos.writeBit(5));
        }
    }

    @Test
    @DisplayName("Huffman codes roundtrip")
    void testHuffmanCodesRoundtrip() throws IOException {
        String[] codes = {"0", "10", "110", "1110", "1111"};
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            for (String code : codes) {
                bos.writeCode(code);
            }
        }

        byte[] data = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(data);

        try (BitInputStream bis = new BitInputStream(bais)) {
            // Read back the codes
            // Code "0" -> 1 bit
            assertEquals(0, bis.readBit());

            // Code "10" -> 2 bits
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());

            // Code "110" -> 3 bits
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());

            // Code "1110" -> 4 bits
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(0, bis.readBit());

            // Code "1111" -> 4 bits
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
            assertEquals(1, bis.readBit());
        }
    }

    @Test
    @DisplayName("Large data roundtrip")
    void testLargeDataRoundtrip() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Write 1000 random bits
        boolean[] bits = new boolean[1000];
        try (BitOutputStream bos = new BitOutputStream(baos)) {
            for (int i = 0; i < 1000; i++) {
                int bit = i % 2; // Alternating pattern
                bits[i] = (bit == 1);
                bos.writeBit(bit);
            }
        }

        byte[] data = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(data);

        // Read back and verify
        try (BitInputStream bis = new BitInputStream(bais)) {
            for (int i = 0; i < 1000; i++) {
                int expected = bits[i] ? 1 : 0;
                assertEquals(expected, bis.readBit(), "Mismatch at bit " + i);
            }
        }
    }

    @Test
    @DisplayName("Partial byte padding calculation")
    void testPaddingCalculation() throws IOException {
        // Test various numbers of bits to ensure padding is correct
        int[] bitCounts = {1, 3, 5, 7, 8, 9, 15, 16, 17};

        for (int bitCount : bitCounts) {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            try (BitOutputStream bos = new BitOutputStream(baos)) {
                for (int i = 0; i < bitCount; i++) {
                    bos.writeBit(1);
                }
                assertEquals(bitCount, bos.getTotalBitsWritten());
            }

            byte[] data = baos.toByteArray();
            int expectedBytes = (bitCount + 7) / 8; // Ceiling division
            assertEquals(expectedBytes, data.length, "Wrong byte count for " + bitCount + " bits");
        }
    }

    @Test
    @DisplayName("Null output stream throws exception")
    void testNullOutputStream() {
        assertThrows(NullPointerException.class, () -> new BitOutputStream(null));
    }

    @Test
    @DisplayName("Null input stream throws exception")
    void testNullInputStream() {
        assertThrows(NullPointerException.class, () -> new BitInputStream(null));
    }

    @Test
    @DisplayName("MSB-first bit ordering")
    void testMSBFirstOrdering() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (BitOutputStream bos = new BitOutputStream(baos)) {
            // Write bits that form 0xAB when written MSB-first
            // 0xAB = 10101011
            bos.writeCode("10101011");
        }

        byte[] data = baos.toByteArray();
        assertEquals(1, data.length);
        assertEquals((byte) 0xAB, data[0]);
    }
}

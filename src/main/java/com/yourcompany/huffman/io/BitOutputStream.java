package com.yourcompany.huffman.io;

import java.io.IOException;
import java.io.OutputStream;

/**
 * A stream that allows writing individual bits to an underlying OutputStream.
 */
public class BitOutputStream implements AutoCloseable {

    private final OutputStream output;
    private int currentByte; // Buffer for the byte being assembled
    private int numBitsFilled; // How many bits are currently in the buffer
    private long totalBitsWritten; // Total bits written BEFORE padding

    public BitOutputStream(OutputStream out) {
        if (out == null) {
            throw new NullPointerException("Output stream is null");
        }
        output = out;
        currentByte = 0;
        numBitsFilled = 0;
        totalBitsWritten = 0;
    }

    /**
     * Writes a single bit (0 or 1) to the stream.
     * @param bit The bit to write (must be 0 or 1).
     * @throws IOException If an I/O error occurs.
     * @throws IllegalArgumentException If the bit is not 0 or 1.
     */
    public void writeBit(int bit) throws IOException {
        if (!(bit == 0 || bit == 1)) {
            throw new IllegalArgumentException("Argument must be 0 or 1");
        }
        // Shift the current byte left by 1 and add the new bit
        currentByte = (currentByte << 1) | bit;
        numBitsFilled++;
        totalBitsWritten++; // Increment total bits

        // If the buffer is full (8 bits), write it to the output stream
        if (numBitsFilled == 8) {
            output.write(currentByte);
            currentByte = 0;
            numBitsFilled = 0;
        }
    }

    /**
     * Writes the Huffman code string (e.g., "01101") as individual bits.
     * @param code The code string to write.
     * @throws IOException If an I/O error occurs.
     */
    public void writeCode(String code) throws IOException {
        for (char c : code.toCharArray()) {
            writeBit(c - '0'); // Convert char '0' or '1' to int 0 or 1
        }
    }

    /**
     * Gets the total number of bits written to the stream so far,
     * excluding any padding bits that might be added on close.
     * @return Total number of bits written.
     */
    public long getTotalBitsWritten() {
        return totalBitsWritten;
    }

    /**
     * Closes the stream. Writes any remaining bits in the buffer,
     * padding with zeros if necessary, to the underlying output stream.
     * The padding bits added here are NOT counted in getTotalBitsWritten().
     * @throws IOException If an I/O error occurs.
     */
    @Override
    public void close() throws IOException {
        // If there are partially filled bits in the buffer, pad with zeros and write
        while (numBitsFilled > 0 && numBitsFilled < 8) {
            // Pad with trailing zeros. Don't increment totalBitsWritten here.
            currentByte = (currentByte << 1); // Shift left, implicit 0 bit added
            numBitsFilled++;
        }
         // Ensure the final byte is written if it's full (or became full after padding)
         if (numBitsFilled == 8) {
             output.write(currentByte);
             numBitsFilled = 0;
             currentByte = 0;
         }
        // output.close(); // Caller should close the underlying stream
    }
} 
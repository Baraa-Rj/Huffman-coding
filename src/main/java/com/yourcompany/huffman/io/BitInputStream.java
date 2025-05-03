package com.yourcompany.huffman.io;

import java.io.IOException;
import java.io.InputStream;

/**
 * Reads bits from an underlying InputStream.
 */
public class BitInputStream implements AutoCloseable {

    private final InputStream input;
    private int currentByte; // The current byte being read from input
    private int numBitsRemaining; // Number of bits left to read in currentByte

    public BitInputStream(InputStream in) {
        if (in == null) {
            throw new NullPointerException("Input stream is null");
        }
        input = in;
        currentByte = 0;
        numBitsRemaining = 0;
    }

    /**
     * Reads the next bit from the stream.
     * @return The next bit (0 or 1), or -1 if the end of the stream is reached.
     * @throws IOException If an I/O error occurs.
     */
    public int readBit() throws IOException {
        // If the current byte buffer is empty, read the next byte from the input stream
        if (numBitsRemaining == 0) {
            currentByte = input.read();
            if (currentByte == -1) {
                return -1; // End of stream
            }
            numBitsRemaining = 8;
        }

        if (numBitsRemaining <= 0) {
             // Should not happen normally after the check above, but defensive check.
             throw new IOException("No bits remaining");
        }

        // Extract the most significant bit remaining
        numBitsRemaining--;
        int bit = (currentByte >> numBitsRemaining) & 1;
        return bit;
    }

    /**
     * Closes the underlying input stream.
     * @throws IOException If an I/O error occurs.
     */
    @Override
    public void close() throws IOException {
        input.close();
        currentByte = -1;
        numBitsRemaining = 0;
    }
} 
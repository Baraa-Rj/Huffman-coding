package com.yourcompany.huffman.util;

/**
 * Utility class for bit-level operations.
 */
public class BitUtils {
    
    /**
     * Private constructor to prevent instantiation of utility class.
     */
    private BitUtils() {
        throw new AssertionError("Utility class should not be instantiated");
    }
    
    /**
     * Checks if a specific bit is set in a byte.
     * 
     * @param b The byte to check
     * @param position The bit position (0-7, where 0 is least significant)
     * @return true if the bit is set (1), false otherwise
     */
    public static boolean isBitSet(byte b, int position) {
        if (position < 0 || position > 7) {
            throw new IllegalArgumentException("Bit position must be between 0 and 7");
        }
        return ((b >> position) & 1) == 1;
    }
    
    /**
     * Sets a specific bit in a byte.
     * 
     * @param b The original byte
     * @param position The bit position (0-7, where 0 is least significant)
     * @param value true to set bit to 1, false to set to 0
     * @return The modified byte
     */
    public static byte setBit(byte b, int position, boolean value) {
        if (position < 0 || position > 7) {
            throw new IllegalArgumentException("Bit position must be between 0 and 7");
        }
        
        if (value) {
            return (byte) (b | (1 << position)); // Set bit to 1
        } else {
            return (byte) (b & ~(1 << position)); // Set bit to 0
        }
    }
    
    /**
     * Counts the number of bits set to 1 in a byte.
     * 
     * @param b The byte to count bits in
     * @return Number of bits set to 1
     */
    public static int countSetBits(byte b) {
        int count = 0;
        for (int i = 0; i < 8; i++) {
            if (isBitSet(b, i)) {
                count++;
            }
        }
        return count;
    }
    
    /**
     * Reverses the bits in a byte.
     * 
     * @param b The byte to reverse
     * @return The byte with bits in reverse order
     */
    public static byte reverseBits(byte b) {
        byte result = 0;
        for (int i = 0; i < 8; i++) {
            // If the bit is set in the original byte, set it in the result
            if (isBitSet(b, i)) {
                result = setBit(result, 7 - i, true);
            }
        }
        return result;
    }
    
    /**
     * Converts a binary string (e.g., "10110") to a byte.
     * The string is treated as most significant bit first.
     * 
     * @param binary The binary string
     * @return The corresponding byte value
     */
    public static byte binaryStringToByte(String binary) {
        if (binary == null || binary.isEmpty()) {
            return 0;
        }
        
        // Ensure the string has at most 8 bits
        if (binary.length() > 8) {
            throw new IllegalArgumentException("Binary string too long, max 8 bits");
        }
        
        byte result = 0;
        for (int i = 0; i < binary.length(); i++) {
            char c = binary.charAt(binary.length() - 1 - i);
            if (c == '1') {
                result = setBit(result, i, true);
            } else if (c != '0') {
                throw new IllegalArgumentException("Binary string may only contain 0 and 1");
            }
        }
        
        return result;
    }
    
    /**
     * Converts a byte to a binary string.
     * The string is most significant bit first.
     * 
     * @param b The byte to convert
     * @return A string of 0s and 1s representing the byte
     */
    public static String byteToBinaryString(byte b) {
        StringBuilder result = new StringBuilder(8);
        for (int i = 7; i >= 0; i--) {
            result.append(isBitSet(b, i) ? '1' : '0');
        }
        return result.toString();
    }
    
    /**
     * Calculates the number of padding bits needed for a given bit count.
     * 
     * @param bitCount The number of bits
     * @return The number of padding bits needed to reach a multiple of 8
     */
    public static byte calculatePaddingBits(long bitCount) {
        return (byte) ((8 - (bitCount % 8)) % 8);
    }
    
    /**
     * Merges two bytes into a short value.
     * 
     * @param highByte The high byte (most significant)
     * @param lowByte The low byte (least significant)
     * @return The combined short value
     */
    public static short bytesToShort(byte highByte, byte lowByte) {
        return (short) (((highByte & 0xFF) << 8) | (lowByte & 0xFF));
    }
    
    /**
     * Splits a short value into two bytes.
     * 
     * @param value The short value to split
     * @return An array of two bytes [highByte, lowByte]
     */
    public static byte[] shortToBytes(short value) {
        byte[] result = new byte[2];
        result[0] = (byte) ((value >> 8) & 0xFF); // High byte
        result[1] = (byte) (value & 0xFF);        // Low byte
        return result;
    }
} 
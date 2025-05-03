package com.yourcompany.huffman.model;

/**
 * Model class to store information about file headers in compressed files.
 */
public class HeaderInfo {
    private final byte paddingBits;
    private final long originalSize;
    private final String extension;
    private final int headerSize;
    
    public HeaderInfo(byte paddingBits, long originalSize, String extension, int headerSize) {
        this.paddingBits = paddingBits;
        this.originalSize = originalSize;
        this.extension = extension;
        this.headerSize = headerSize;
    }
    
    public byte getPaddingBits() {
        return paddingBits;
    }
    
    public long getOriginalSize() {
        return originalSize;
    }
    
    public String getExtension() {
        return extension;
    }
    
    public int getHeaderSize() {
        return headerSize;
    }
} 
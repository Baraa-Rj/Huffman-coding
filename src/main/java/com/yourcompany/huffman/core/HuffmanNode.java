package com.yourcompany.huffman.core;

// Represents a node in the Huffman tree
public class HuffmanNode implements Comparable<HuffmanNode> {

    public final Byte data; // Use Byte wrapper class to allow null for internal nodes
    public final int frequency;
    public final HuffmanNode left, right;

    // Constructor for leaf nodes
    public HuffmanNode(Byte data, int frequency) {
        this.data = data;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    // Constructor for internal nodes
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
        this.data = null; // Internal nodes don't store a character
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }

    // Check if the node is a leaf node
    public boolean isLeaf() {
        return left == null && right == null;
    }

    // Compare nodes based on frequency for PriorityQueue
    @Override
    public int compareTo(HuffmanNode other) {
        return this.frequency - other.frequency;
    }

    @Override
    public String toString() {
        return "HuffmanNode{" +
               "data=" + (data != null ? String.format("0x%02X", data) : "null") +
               ", frequency=" + frequency +
               '}';
    }
} 
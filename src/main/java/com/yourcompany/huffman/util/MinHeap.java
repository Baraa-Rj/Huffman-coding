package com.yourcompany.huffman.util;

import com.yourcompany.huffman.core.HuffmanNode;

/**
 * Custom MinHeap implementation for the Huffman algorithm.
 * A min-heap is a complete binary tree where the value of each node is less than or equal 
 * to the values of its children. This implementation is specifically designed to work with
 * HuffmanNode objects, using their frequencies for comparison.
 */
public class MinHeap {
    // Internal array-based representation of the heap using our custom ArrayList
    private final CustomArrayList<HuffmanNode> heap;
    
    /**
     * Constructs an empty min-heap.
     */
    public MinHeap() {
        heap = new CustomArrayList<>();
    }
    
    /**
     * Constructs a min-heap from an array of HuffmanNodes.
     * 
     * @param nodes Array of HuffmanNodes to initialize the heap with
     */
    public MinHeap(HuffmanNode[] nodes) {
        heap = new CustomArrayList<>(nodes.length);
        
        // Add all nodes to the heap
        for (HuffmanNode node : nodes) {
            heap.add(node);
        }
        
        // Heapify the entire array
        buildHeap();
    }
    
    /**
     * Builds a min-heap from the current unordered array.
     * Time complexity: O(n)
     */
    private void buildHeap() {
        // Start from the last non-leaf node and heapify downward
        for (int i = (size() / 2) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }
    
    /**
     * Returns the size of the heap.
     * 
     * @return The number of elements in the heap
     */
    public int size() {
        return heap.size();
    }
    
    /**
     * Checks if the heap is empty.
     * 
     * @return true if the heap is empty, false otherwise
     */
    public boolean isEmpty() {
        return heap.isEmpty();
    }
    
    /**
     * Inserts a node into the heap.
     * Time complexity: O(log n)
     * 
     * @param node The HuffmanNode to insert
     */
    public void insert(HuffmanNode node) {
        // Add the node to the end of the heap
        heap.add(node);
        
        // Adjust its position
        siftUp(heap.size() - 1);
    }
    
    /**
     * Removes and returns the minimum element from the heap.
     * Time complexity: O(log n)
     * 
     * @return The minimum element (root of the heap)
     * @throws IllegalStateException if the heap is empty
     */
    public HuffmanNode extractMin() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot extract from an empty heap");
        }
        
        // The root is the minimum element
        HuffmanNode min = heap.get(0);
        
        // Replace the root with the last element
        HuffmanNode lastNode = heap.remove(heap.size() - 1);
        
        if (!isEmpty()) {
            heap.set(0, lastNode);
            // Restore the heap property
            siftDown(0);
        }
        
        return min;
    }
    
    /**
     * Returns the minimum element without removing it.
     * Time complexity: O(1)
     * 
     * @return The minimum element (root of the heap)
     * @throws IllegalStateException if the heap is empty
     */
    public HuffmanNode findMin() {
        if (isEmpty()) {
            throw new IllegalStateException("Cannot find minimum in an empty heap");
        }
        return heap.get(0);
    }
    
    /**
     * Move a node up in the tree to its correct position.
     * Time complexity: O(log n)
     * 
     * @param index The index of the node to move up
     */
    private void siftUp(int index) {
        // Calculate parent index
        int parentIndex = (index - 1) / 2;
        
        // While we're not at the root and the parent's frequency is greater
        while (index > 0 && compareNodes(heap.get(index), heap.get(parentIndex)) < 0) {
            // Swap with parent
            swap(index, parentIndex);
            // Move up to parent's index
            index = parentIndex;
            // Recalculate parent index
            parentIndex = (index - 1) / 2;
        }
    }
    
    /**
     * Move a node down in the tree to its correct position.
     * Time complexity: O(log n)
     * 
     * @param index The index of the node to move down
     */
    private void siftDown(int index) {
        int minIndex = index;
        int leftChild = 2 * index + 1;
        int rightChild = 2 * index + 2;
        
        // Check if left child is smaller than current minimum
        if (leftChild < heap.size() && compareNodes(heap.get(leftChild), heap.get(minIndex)) < 0) {
            minIndex = leftChild;
        }
        
        // Check if right child is smaller than current minimum
        if (rightChild < heap.size() && compareNodes(heap.get(rightChild), heap.get(minIndex)) < 0) {
            minIndex = rightChild;
        }
        
        // If the minimum is not the current index, swap and continue sifting down
        if (minIndex != index) {
            swap(index, minIndex);
            siftDown(minIndex);
        }
    }
    
    /**
     * Swaps two elements in the heap.
     * 
     * @param i The index of the first element
     * @param j The index of the second element
     */
    private void swap(int i, int j) {
        HuffmanNode temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
    
    /**
     * Compares two HuffmanNodes based on their frequency.
     * For nodes with the same frequency, compare by data if available.
     * 
     * @param a The first node
     * @param b The second node
     * @return Negative if a < b, positive if a > b, zero if equal
     */
    private int compareNodes(HuffmanNode a, HuffmanNode b) {
        int freqComparison = Integer.compare(a.frequency, b.frequency);
        
        // If frequencies are equal and both nodes have data, compare the data
        if (freqComparison == 0 && a.isLeaf() && b.isLeaf()) {
            return Byte.compare(a.data, b.data);
        }
        
        return freqComparison;
    }
    
    /**
     * Returns a string representation of the heap.
     * 
     * @return String representation of the heap
     */
    @Override
    public String toString() {
        if (isEmpty()) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < heap.size(); i++) {
            HuffmanNode node = heap.get(i);
            if (node.isLeaf()) {
                sb.append(String.format("(%s:%d)", StringUtils.formatByte(node.data), node.frequency));
            } else {
                sb.append(String.format("(Internal:%d)", node.frequency));
            }
            
            if (i < heap.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
} 
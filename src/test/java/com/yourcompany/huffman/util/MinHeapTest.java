package com.yourcompany.huffman.util;

import com.yourcompany.huffman.core.HuffmanNode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MinHeap Tests")
class MinHeapTest {

    private MinHeap heap;

    @BeforeEach
    void setUp() {
        heap = new MinHeap();
    }

    @Test
    @DisplayName("Empty heap")
    void testEmptyHeap() {
        assertTrue(heap.isEmpty());
        assertEquals(0, heap.size());
    }

    @Test
    @DisplayName("Insert and extract single element")
    void testSingleElement() {
        HuffmanNode node = new HuffmanNode((byte) 'A', 5);
        heap.insert(node);

        assertFalse(heap.isEmpty());
        assertEquals(1, heap.size());

        HuffmanNode extracted = heap.extractMin();
        assertEquals(5, extracted.frequency);
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Insert multiple elements and extract in order")
    void testMultipleElementsInOrder() {
        heap.insert(new HuffmanNode((byte) 'A', 10));
        heap.insert(new HuffmanNode((byte) 'B', 5));
        heap.insert(new HuffmanNode((byte) 'C', 15));
        heap.insert(new HuffmanNode((byte) 'D', 3));
        heap.insert(new HuffmanNode((byte) 'E', 20));

        assertEquals(5, heap.size());

        // Should extract in ascending frequency order
        assertEquals(3, heap.extractMin().frequency);
        assertEquals(5, heap.extractMin().frequency);
        assertEquals(10, heap.extractMin().frequency);
        assertEquals(15, heap.extractMin().frequency);
        assertEquals(20, heap.extractMin().frequency);

        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("FindMin doesn't remove element")
    void testFindMin() {
        heap.insert(new HuffmanNode((byte) 'A', 10));
        heap.insert(new HuffmanNode((byte) 'B', 5));
        heap.insert(new HuffmanNode((byte) 'C', 15));

        HuffmanNode min = heap.findMin();
        assertEquals(5, min.frequency);
        assertEquals(3, heap.size()); // Size should not change
    }

    @Test
    @DisplayName("Insert internal nodes")
    void testInternalNodes() {
        HuffmanNode left = new HuffmanNode((byte) 'A', 5);
        HuffmanNode right = new HuffmanNode((byte) 'B', 3);
        HuffmanNode parent = new HuffmanNode(8, left, right);

        heap.insert(parent);
        heap.insert(new HuffmanNode((byte) 'C', 10));
        heap.insert(new HuffmanNode((byte) 'D', 6));

        assertEquals(8, heap.extractMin().frequency);
        assertEquals(6, heap.extractMin().frequency);
        assertEquals(10, heap.extractMin().frequency);
    }

    @Test
    @DisplayName("Constructor with array")
    void testConstructorWithArray() {
        HuffmanNode[] nodes = {
            new HuffmanNode((byte) 'A', 15),
            new HuffmanNode((byte) 'B', 5),
            new HuffmanNode((byte) 'C', 10),
            new HuffmanNode((byte) 'D', 20)
        };

        MinHeap heapFromArray = new MinHeap(nodes);

        assertEquals(4, heapFromArray.size());
        assertEquals(5, heapFromArray.extractMin().frequency);
        assertEquals(10, heapFromArray.extractMin().frequency);
        assertEquals(15, heapFromArray.extractMin().frequency);
        assertEquals(20, heapFromArray.extractMin().frequency);
    }

    @Test
    @DisplayName("Heap property maintained after multiple operations")
    void testHeapPropertyMaintained() {
        // Insert in random order
        heap.insert(new HuffmanNode((byte) 'A', 50));
        heap.insert(new HuffmanNode((byte) 'B', 10));
        heap.insert(new HuffmanNode((byte) 'C', 30));
        heap.insert(new HuffmanNode((byte) 'D', 20));
        heap.insert(new HuffmanNode((byte) 'E', 40));
        heap.insert(new HuffmanNode((byte) 'F', 5));
        heap.insert(new HuffmanNode((byte) 'G', 25));

        // Extract all and verify ascending order
        int lastFreq = 0;
        while (!heap.isEmpty()) {
            int freq = heap.extractMin().frequency;
            assertTrue(freq >= lastFreq, "Heap property violated");
            lastFreq = freq;
        }
    }

    @Test
    @DisplayName("Same frequency nodes comparison")
    void testSameFrequency() {
        heap.insert(new HuffmanNode((byte) 'A', 10));
        heap.insert(new HuffmanNode((byte) 'B', 10));
        heap.insert(new HuffmanNode((byte) 'C', 10));

        // All have frequency 10, should still work correctly
        assertEquals(3, heap.size());
        assertEquals(10, heap.extractMin().frequency);
        assertEquals(10, heap.extractMin().frequency);
        assertEquals(10, heap.extractMin().frequency);
    }

    @Test
    @DisplayName("Large number of elements")
    void testLargeNumberOfElements() {
        int numElements = 1000;

        for (int i = numElements; i > 0; i--) {
            heap.insert(new HuffmanNode((byte) (i % 256), i));
        }

        assertEquals(numElements, heap.size());

        // Verify all extracted in ascending order
        int lastFreq = 0;
        for (int i = 0; i < numElements; i++) {
            int freq = heap.extractMin().frequency;
            assertTrue(freq >= lastFreq);
            lastFreq = freq;
        }

        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Extract from empty heap throws exception")
    void testExtractFromEmptyHeap() {
        assertThrows(IllegalStateException.class, () -> heap.extractMin());
    }

    @Test
    @DisplayName("FindMin on empty heap throws exception")
    void testFindMinOnEmptyHeap() {
        assertThrows(IllegalStateException.class, () -> heap.findMin());
    }

    @Test
    @DisplayName("Huffman algorithm simulation")
    void testHuffmanAlgorithmSimulation() {
        // Simulate building a Huffman tree
        // Frequencies: A=5, B=3, C=2
        heap.insert(new HuffmanNode((byte) 'A', 5));
        heap.insert(new HuffmanNode((byte) 'B', 3));
        heap.insert(new HuffmanNode((byte) 'C', 2));

        assertEquals(3, heap.size());

        // First merge: C(2) + B(3) = 5
        HuffmanNode left1 = heap.extractMin();   // C:2
        HuffmanNode right1 = heap.extractMin();  // B:3
        HuffmanNode parent1 = new HuffmanNode(5, left1, right1);
        heap.insert(parent1);

        assertEquals(2, heap.size());

        // Second merge: A(5) + Internal(5) = 10
        HuffmanNode left2 = heap.extractMin();   // Either A:5 or Internal:5
        HuffmanNode right2 = heap.extractMin();  // The other 5
        HuffmanNode root = new HuffmanNode(10, left2, right2);

        assertEquals(0, heap.size());
        assertEquals(10, root.frequency);
        assertFalse(root.isLeaf());
    }

    @Test
    @DisplayName("Single node heap edge case")
    void testSingleNodeHeap() {
        heap.insert(new HuffmanNode((byte) 'A', 100));

        HuffmanNode node = heap.findMin();
        assertEquals(100, node.frequency);
        assertEquals((byte) 'A', node.data);

        HuffmanNode extracted = heap.extractMin();
        assertEquals(100, extracted.frequency);
        assertTrue(heap.isEmpty());
    }

    @Test
    @DisplayName("Negative frequency values")
    void testNegativeFrequency() {
        // Although frequencies shouldn't be negative in Huffman,
        // the heap should still maintain order
        heap.insert(new HuffmanNode((byte) 'A', -5));
        heap.insert(new HuffmanNode((byte) 'B', -10));
        heap.insert(new HuffmanNode((byte) 'C', 0));
        heap.insert(new HuffmanNode((byte) 'D', 5));

        assertEquals(-10, heap.extractMin().frequency);
        assertEquals(-5, heap.extractMin().frequency);
        assertEquals(0, heap.extractMin().frequency);
        assertEquals(5, heap.extractMin().frequency);
    }
}

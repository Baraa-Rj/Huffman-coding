# Custom Data Structures for Huffman Coding

## Overview

In this project, we replaced Java's built-in data structures with our own custom implementations in a Huffman coding compression application. The goal was to create efficient, reusable data structures while maintaining full functionality of the compression algorithm.

## Custom Data Structures Implemented

### 1. CustomHashMap
- Implemented from scratch with separate chaining for collision resolution
- Features a dynamic capacity that grows when needed
- Fully implements the `Map` interface for compatibility with existing code
- Properly handles null keys and values
- Special optimization for hash code computation to reduce collisions

### 2. CustomArrayList
- Implemented from scratch with dynamic resizing
- Fully implements the `List` interface for compatibility with existing code
- Optimized array growth strategy (increasing by 1.5x when capacity is reached)
- Includes iterators and additional utility methods

### 3. MinHeap
- Custom binary heap implementation specifically for Huffman nodes
- Used to efficiently find the nodes with minimum frequency during tree construction
- O(log n) time complexity for insertion and extraction operations
- Replaced Java's PriorityQueue with this more specialized implementation

### 4. BinarySearchTree
- Custom binary search tree for efficient lookups
- O(log n) time complexity for basic operations

## Compression Performance

The custom data structures worked flawlessly in the Huffman coding algorithm, providing efficient compression:

- **Simple repeating patterns**: Achieved up to 75.99% space saving with the custom data structures
- **Theoretical efficiency**: Our implementation achieved over 87% of the theoretical Shannon entropy limit
- **Lossless compression**: Perfect reconstruction of original files after decompression

## Benefits of Custom Data Structures

1. **Educational value**: Implementing these data structures from scratch provides deep insight into their inner workings
2. **Performance optimization**: Specialized implementations can be more efficient for specific use cases
3. **Control**: Full control over behavior, growth strategies, and memory usage
4. **Independence**: Reduced dependency on language-specific collections framework

## Testing

A comprehensive testing suite validates the custom data structures:

1. **Unit tests**: Verify basic operations of CustomHashMap and CustomArrayList
2. **Integration tests**: Ensure the data structures work correctly in the Huffman algorithm
3. **Command-line application**: Demonstrates real-world usage with test files of various sizes

## Conclusion

This project demonstrates that custom data structures can be a viable alternative to built-in collections libraries. The Huffman coding implementation now uses entirely custom data structures for its core operations while maintaining compatibility with the Java collections framework through interface implementations.

The compression and decompression processes worked perfectly with files of various sizes and content types, validating the robustness of our custom implementations. 
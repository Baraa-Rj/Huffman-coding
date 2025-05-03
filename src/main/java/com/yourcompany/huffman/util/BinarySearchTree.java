package com.yourcompany.huffman.util;

/**
 * Custom BinarySearchTree implementation for byte values.
 * A binary search tree is a binary tree where each node has a key and value,
 * with the property that for any node, all keys in its left subtree are less than
 * the node's key, and all keys in its right subtree are greater than the node's key.
 */
public class BinarySearchTree<V> {
    
    private Node<V> root;
    private int size;
    
    /**
     * Inner class representing a node in the binary search tree.
     * @param <V> The type of value stored in the node
     */
    private static class Node<V> {
        private final byte key;
        private V value;
        private Node<V> left;
        private Node<V> right;
        
        public Node(byte key, V value) {
            this.key = key;
            this.value = value;
            this.left = null;
            this.right = null;
        }
    }
    
    /**
     * Constructs an empty binary search tree.
     */
    public BinarySearchTree() {
        this.root = null;
        this.size = 0;
    }
    
    /**
     * Returns the number of key-value pairs in the BST.
     * 
     * @return The size of the tree
     */
    public int size() {
        return size;
    }
    
    /**
     * Checks if the tree is empty.
     * 
     * @return true if the tree is empty, false otherwise
     */
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Inserts a key-value pair into the BST.
     * If the key already exists, updates the value.
     * 
     * @param key The byte key
     * @param value The value to associate with the key
     */
    public void put(byte key, V value) {
        root = put(root, key, value);
    }
    
    /**
     * Recursive helper method for put.
     * 
     * @param node The current node
     * @param key The key to insert
     * @param value The value to associate with the key
     * @return The updated node
     */
    private Node<V> put(Node<V> node, byte key, V value) {
        if (node == null) {
            size++;
            return new Node<>(key, value);
        }
        
        if (key < node.key) {
            node.left = put(node.left, key, value);
        } else if (key > node.key) {
            node.right = put(node.right, key, value);
        } else {
            // Key already exists, update value
            node.value = value;
        }
        
        return node;
    }
    
    /**
     * Gets the value associated with a key.
     * 
     * @param key The key to look up
     * @return The value associated with the key, or null if the key doesn't exist
     */
    public V get(byte key) {
        Node<V> node = get(root, key);
        return (node == null) ? null : node.value;
    }
    
    /**
     * Recursive helper method for get.
     * 
     * @param node The current node
     * @param key The key to look up
     * @return The node containing the key, or null if not found
     */
    private Node<V> get(Node<V> node, byte key) {
        if (node == null) {
            return null;
        }
        
        if (key < node.key) {
            return get(node.left, key);
        } else if (key > node.key) {
            return get(node.right, key);
        } else {
            // Found the key
            return node;
        }
    }
    
    /**
     * Checks if the tree contains a key.
     * 
     * @param key The key to check for
     * @return true if the key exists in the tree, false otherwise
     */
    public boolean contains(byte key) {
        return get(key) != null;
    }
    
    /**
     * Removes a key (and its associated value) from the BST.
     * 
     * @param key The key to remove
     * @return true if the key was removed, false if it wasn't in the tree
     */
    public boolean remove(byte key) {
        int initialSize = size;
        root = remove(root, key);
        return size < initialSize;
    }
    
    /**
     * Recursive helper method for remove.
     * 
     * @param node The current node
     * @param key The key to remove
     * @return The updated node
     */
    private Node<V> remove(Node<V> node, byte key) {
        if (node == null) {
            return null; // Key not found
        }
        
        if (key < node.key) {
            node.left = remove(node.left, key);
        } else if (key > node.key) {
            node.right = remove(node.right, key);
        } else {
            // Found the node to remove
            
            // Case 1: Node with no children or only one child
            if (node.left == null) {
                size--;
                return node.right;
            } else if (node.right == null) {
                size--;
                return node.left;
            }
            
            // Case 2: Node with two children
            // Find the minimum node in the right subtree (successor)
            Node<V> successor = findMin(node.right);
            
            // Create a new node with the successor's key and value
            Node<V> newNode = new Node<>(successor.key, successor.value);
            newNode.left = node.left;
            newNode.right = remove(node.right, successor.key); // Remove the successor from the right subtree
            
            return newNode;
        }
        
        return node;
    }
    
    /**
     * Finds the node with the minimum key in a subtree.
     * 
     * @param node The root of the subtree
     * @return The node with the minimum key
     */
    private Node<V> findMin(Node<V> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }
    
    /**
     * Returns the minimum key in the BST.
     * 
     * @return The minimum byte key
     * @throws IllegalStateException if the tree is empty
     */
    public byte minKey() {
        if (isEmpty()) {
            throw new IllegalStateException("Tree is empty");
        }
        return findMin(root).key;
    }
    
    /**
     * Finds the node with the maximum key in a subtree.
     * 
     * @param node The root of the subtree
     * @return The node with the maximum key
     */
    private Node<V> findMax(Node<V> node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }
    
    /**
     * Returns the maximum key in the BST.
     * 
     * @return The maximum byte key
     * @throws IllegalStateException if the tree is empty
     */
    public byte maxKey() {
        if (isEmpty()) {
            throw new IllegalStateException("Tree is empty");
        }
        return findMax(root).key;
    }
    
    /**
     * Clears all nodes from the tree.
     */
    public void clear() {
        root = null;
        size = 0;
    }
    
    /**
     * Returns a string representation of the BST.
     * 
     * @return String representation of the tree
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("BinarySearchTree[size=").append(size).append(", ");
        inOrderTraversal(root, sb);
        sb.append("]");
        return sb.toString();
    }
    
    /**
     * Performs an in-order traversal of the tree for the toString method.
     * 
     * @param node The current node
     * @param sb StringBuilder to append nodes to
     */
    private void inOrderTraversal(Node<V> node, StringBuilder sb) {
        if (node == null) return;
        
        if (node.left != null) {
            inOrderTraversal(node.left, sb);
            sb.append(", ");
        }
        
        sb.append(StringUtils.formatByte(node.key)).append("->").append(node.value);
        
        if (node.right != null) {
            sb.append(", ");
            inOrderTraversal(node.right, sb);
        }
    }
} 
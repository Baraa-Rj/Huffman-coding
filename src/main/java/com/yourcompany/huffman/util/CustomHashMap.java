package com.yourcompany.huffman.util;

import java.util.*;

/**
 * Custom HashMap implementation from scratch.
 * Uses an array of buckets with linked lists for collision resolution (separate chaining).
 * Implements the Map interface for better compatibility.
 * 
 * @param <K> The type of keys in this map
 * @param <V> The type of values in this map
 */
public class CustomHashMap<K, V> implements Map<K, V> {
    
    // Inner class for key-value entries
    private static class Entry<K, V> implements Map.Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;
        
        Entry(K key, V value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
        
        @Override
        public K getKey() {
            return key;
        }
        
        @Override
        public V getValue() {
            return value;
        }
        
        @Override
        public V setValue(V value) {
            V oldValue = this.value;
            this.value = value;
            return oldValue;
        }
        
        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Map.Entry))
                return false;
            Map.Entry<?,?> e = (Map.Entry<?,?>)o;
            return Objects.equals(key, e.getKey()) &&
                   Objects.equals(value, e.getValue());
        }
        
        @Override
        public int hashCode() {
            return (key == null ? 0 : key.hashCode()) ^
                   (value == null ? 0 : value.hashCode());
        }
    }
    
    // Default initial capacity
    private static final int DEFAULT_CAPACITY = 16;
    
    // Default load factor
    private static final float DEFAULT_LOAD_FACTOR = 0.75f;
    
    // Array of buckets, each bucket is a linked list of entries
    private Entry<K, V>[] buckets;
    
    // Number of key-value pairs in the map
    private int size;
    
    // Load factor, determines when to resize
    private final float loadFactor;
    
    // Threshold for resizing (capacity * loadFactor)
    private int threshold;
    
    /**
     * Constructs an empty HashMap with default capacity and load factor.
     */
    @SuppressWarnings("unchecked")
    public CustomHashMap() {
        this.loadFactor = DEFAULT_LOAD_FACTOR;
        this.buckets = (Entry<K, V>[]) new Entry[DEFAULT_CAPACITY];
        this.size = 0;
        this.threshold = (int) (DEFAULT_CAPACITY * loadFactor);
    }
    
    /**
     * Constructs an empty HashMap with specified initial capacity and default load factor.
     * 
     * @param initialCapacity The initial capacity of the HashMap
     */
    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity) {
        this.loadFactor = DEFAULT_LOAD_FACTOR;
        this.buckets = (Entry<K, V>[]) new Entry[initialCapacity];
        this.size = 0;
        this.threshold = (int) (initialCapacity * loadFactor);
    }
    
    /**
     * Constructs an empty HashMap with specified initial capacity and load factor.
     * 
     * @param initialCapacity The initial capacity of the HashMap
     * @param loadFactor The load factor of the HashMap
     */
    @SuppressWarnings("unchecked")
    public CustomHashMap(int initialCapacity, float loadFactor) {
        this.loadFactor = loadFactor;
        this.buckets = (Entry<K, V>[]) new Entry[initialCapacity];
        this.size = 0;
        this.threshold = (int) (initialCapacity * loadFactor);
    }
    
    /**
     * Returns the value to which the specified key is mapped,
     * or null if this map contains no mapping for the key.
     * 
     * @param key The key whose associated value is to be returned
     * @return The value associated with the key, or null if not found
     */
    @Override
    public V get(Object key) {
        if (key == null) {
            return getForNullKey();
        }
        
        int hash = hash(key);
        int index = indexFor(hash, buckets.length);
        Entry<K, V> entry = buckets[index];
        
        while (entry != null) {
            if (hash == hash(entry.key) && (key == entry.key || key.equals(entry.key))) {
                return entry.value;
            }
            entry = entry.next;
        }
        return null;
    }
    
    /**
     * Special handling for null keys.
     */
    private V getForNullKey() {
        Entry<K, V> entry = buckets[0];
        while (entry != null) {
            if (entry.key == null) {
                return entry.value;
            }
            entry = entry.next;
        }
        return null;
    }
    
    /**
     * Associates the specified value with the specified key in this map.
     * If the map previously contained a mapping for the key, the old value is replaced.
     * 
     * @param key The key with which the specified value is to be associated
     * @param value The value to be associated with the specified key
     * @return The previous value associated with the key, or null if there was no mapping
     */
    @Override
    public V put(K key, V value) {
        if (key == null) {
            return putForNullKey(value);
        }
        
        int hash = hash(key);
        int index = indexFor(hash, buckets.length);
        
        // Check if key already exists
        for (Entry<K, V> entry = buckets[index]; entry != null; entry = entry.next) {
            if (hash == hash(entry.key) && (key == entry.key || key.equals(entry.key))) {
                V oldValue = entry.value;
                entry.value = value;
                return oldValue;
            }
        }
        
        // Key doesn't exist, add new entry
        addEntry(hash, key, value, index);
        return null;
    }
    
    /**
     * Special handling for null keys.
     */
    private V putForNullKey(V value) {
        for (Entry<K, V> entry = buckets[0]; entry != null; entry = entry.next) {
            if (entry.key == null) {
                V oldValue = entry.value;
                entry.value = value;
                return oldValue;
            }
        }
        
        addEntry(0, null, value, 0);
        return null;
    }
    
    /**
     * Adds a new entry with the specified key, value and hash code to the specified bucket.
     * If the capacity reaches the threshold, the map is resized.
     */
    private void addEntry(int hash, K key, V value, int bucketIndex) {
        Entry<K, V> entry = buckets[bucketIndex];
        buckets[bucketIndex] = new Entry<>(key, value);
        buckets[bucketIndex].next = entry;
        
        if (size++ >= threshold) {
            resize(2 * buckets.length);
        }
    }
    
    /**
     * Removes the mapping for the specified key from this map if present.
     * 
     * @param key The key whose mapping is to be removed from the map
     * @return The previous value associated with the key, or null if there was no mapping
     */
    @Override
    public V remove(Object key) {
        if (key == null) {
            return removeForNullKey();
        }
        
        int hash = hash(key);
        int index = indexFor(hash, buckets.length);
        
        Entry<K, V> prev = null;
        Entry<K, V> entry = buckets[index];
        
        while (entry != null) {
            if (hash == hash(entry.key) && (key == entry.key || key.equals(entry.key))) {
                if (prev == null) {
                    buckets[index] = entry.next;
                } else {
                    prev.next = entry.next;
                }
                size--;
                return entry.value;
            }
            prev = entry;
            entry = entry.next;
        }
        
        return null;
    }
    
    /**
     * Special handling for null keys.
     */
    private V removeForNullKey() {
        Entry<K, V> prev = null;
        Entry<K, V> entry = buckets[0];
        
        while (entry != null) {
            if (entry.key == null) {
                if (prev == null) {
                    buckets[0] = entry.next;
                } else {
                    prev.next = entry.next;
                }
                size--;
                return entry.value;
            }
            prev = entry;
            entry = entry.next;
        }
        
        return null;
    }
    
    /**
     * Rehashes the contents of this map into a new array with a larger capacity.
     * 
     * @param newCapacity The new capacity
     */
    @SuppressWarnings("unchecked")
    private void resize(int newCapacity) {
        Entry<K, V>[] oldBuckets = buckets;
        int oldCapacity = oldBuckets.length;
        
        // Check if we've reached the maximum array size
        if (oldCapacity == Integer.MAX_VALUE) {
            threshold = Integer.MAX_VALUE;
            return;
        }
        
        // Create new array with double capacity
        Entry<K, V>[] newBuckets = (Entry<K, V>[]) new Entry[newCapacity];
        
        // Transfer all entries to the new array
        transfer(newBuckets);
        buckets = newBuckets;
        threshold = (int) (newCapacity * loadFactor);
    }
    
    /**
     * Transfers all entries from current buckets array to the new one.
     */
    private void transfer(Entry<K, V>[] newBuckets) {
        int newCapacity = newBuckets.length;
        
        for (Entry<K, V> entry : buckets) {
            while (entry != null) {
                Entry<K, V> next = entry.next;
                int index = indexFor(hash(entry.key), newCapacity);
                
                entry.next = newBuckets[index];
                newBuckets[index] = entry;
                
                entry = next;
            }
        }
    }
    
    /**
     * Returns a hash value for the specified key.
     */
    private int hash(Object key) {
        int h;
        return (key == null) ? 0 : (h = key.hashCode()) ^ (h >>> 16);
    }
    
    /**
     * Returns the index for the specified hash code.
     */
    private int indexFor(int hash, int length) {
        return hash & (length - 1);
    }
    
    /**
     * Returns the number of key-value mappings in this map.
     * 
     * @return The size of the map
     */
    @Override
    public int size() {
        return size;
    }
    
    /**
     * Returns true if this map contains no key-value mappings.
     * 
     * @return true if the map is empty, false otherwise
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Returns true if this map contains a mapping for the specified key.
     * 
     * @param key The key whose presence in this map is to be tested
     * @return true if this map contains a mapping for the specified key, false otherwise
     */
    @Override
    public boolean containsKey(Object key) {
        if (key == null) {
            // Check if an entry with null key exists in bucket[0]
            for (Entry<K, V> entry = buckets[0]; entry != null; entry = entry.next) {
                if (entry.key == null) {
                    return true;
                }
            }
            return false;
        }

        int hash = hash(key);
        int index = indexFor(hash, buckets.length);

        for (Entry<K, V> entry = buckets[index]; entry != null; entry = entry.next) {
            if (hash == hash(entry.key) && (key == entry.key || key.equals(entry.key))) {
                return true;
            }
        }

        return false;
    }
    
    /**
     * Returns true if this map maps one or more keys to the specified value.
     */
    @Override
    public boolean containsValue(Object value) {
        if (value == null) {
            for (Entry<K, V> bucket : buckets) {
                for (Entry<K, V> entry = bucket; entry != null; entry = entry.next) {
                    if (entry.value == null) {
                        return true;
                    }
                }
            }
        } else {
            for (Entry<K, V> bucket : buckets) {
                for (Entry<K, V> entry = bucket; entry != null; entry = entry.next) {
                    if (value.equals(entry.value)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    /**
     * Copies all of the mappings from the specified map to this map.
     */
    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }
    
    /**
     * Returns a Set view of the keys contained in this map.
     */
    @Override
    public Set<K> keySet() {
        Set<K> keys = new HashSet<>();
        for (Entry<K, V> bucket : buckets) {
            for (Entry<K, V> entry = bucket; entry != null; entry = entry.next) {
                keys.add(entry.key);
            }
        }
        return keys;
    }
    
    /**
     * Returns a Collection view of the values contained in this map.
     */
    @Override
    public Collection<V> values() {
        List<V> values = new ArrayList<>();
        for (Entry<K, V> bucket : buckets) {
            for (Entry<K, V> entry = bucket; entry != null; entry = entry.next) {
                values.add(entry.value);
            }
        }
        return values;
    }
    
    /**
     * Returns a Set view of the mappings contained in this map.
     */
    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> entries = new HashSet<>();
        for (Entry<K, V> bucket : buckets) {
            for (Entry<K, V> entry = bucket; entry != null; entry = entry.next) {
                entries.add(entry);
            }
        }
        return entries;
    }
    
    /**
     * Returns a string representation of this map.
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        
        for (Entry<K, V> bucket : buckets) {
            Entry<K, V> entry = bucket;
            while (entry != null) {
                if (!first) {
                    sb.append(", ");
                }
                first = false;
                
                if (entry.key == null) {
                    sb.append("null");
                } else {
                    sb.append(entry.key);
                }
                
                sb.append("=");
                
                if (entry.value == null) {
                    sb.append("null");
                } else {
                    sb.append(entry.value);
                }
                
                entry = entry.next;
            }
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    /**
     * Removes all of the mappings from this map.
     */
    @Override
    @SuppressWarnings("unchecked")
    public void clear() {
        buckets = (Entry<K, V>[]) new Entry[DEFAULT_CAPACITY];
        size = 0;
        threshold = (int) (DEFAULT_CAPACITY * loadFactor);
    }
    
    /**
     * Returns the value for the specified key, or the default value if this map
     * contains no mapping for the key.
     * 
     * @param key The key whose associated value is to be returned
     * @param defaultValue The default value to return if no mapping for the key
     * @return The value associated with the key, or defaultValue if not found
     */
    @Override
    public V getOrDefault(Object key, V defaultValue) {
        V value = get(key);
        return (value != null) ? value : defaultValue;
    }
} 
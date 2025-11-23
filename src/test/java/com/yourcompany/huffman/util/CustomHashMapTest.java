package com.yourcompany.huffman.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CustomHashMap Tests")
class CustomHashMapTest {

    private CustomHashMap<String, Integer> map;

    @BeforeEach
    void setUp() {
        map = new CustomHashMap<>();
    }

    @Test
    @DisplayName("Put and get basic operations")
    void testPutAndGet() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        assertEquals(1, map.get("one"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
        assertNull(map.get("four"));
    }

    @Test
    @DisplayName("Put with null key")
    void testPutNullKey() {
        map.put(null, 100);
        assertEquals(100, map.get(null));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("Put with null value")
    void testPutNullValue() {
        map.put("key", null);
        assertNull(map.get("key"));
        assertTrue(map.containsKey("key"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("ContainsKey with null key and null value - Bug fix verification")
    void testContainsKeyNullKeyWithNullValue() {
        map.put(null, null);
        assertTrue(map.containsKey(null), "Should contain null key even with null value");
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("ContainsKey with null key and non-null value")
    void testContainsKeyNullKeyWithNonNullValue() {
        map.put(null, 42);
        assertTrue(map.containsKey(null), "Should contain null key with non-null value");
    }

    @Test
    @DisplayName("ContainsKey returns false when null key doesn't exist")
    void testContainsKeyNullKeyNotPresent() {
        map.put("key", 1);
        assertFalse(map.containsKey(null), "Should not contain null key when not added");
    }

    @Test
    @DisplayName("Update existing key")
    void testUpdateExistingKey() {
        map.put("key", 1);
        Integer oldValue = map.put("key", 2);

        assertEquals(1, oldValue);
        assertEquals(2, map.get("key"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("Remove operation")
    void testRemove() {
        map.put("one", 1);
        map.put("two", 2);

        Integer removed = map.remove("one");
        assertEquals(1, removed);
        assertNull(map.get("one"));
        assertEquals(1, map.size());
    }

    @Test
    @DisplayName("Remove null key")
    void testRemoveNullKey() {
        map.put(null, 100);
        Integer removed = map.remove(null);

        assertEquals(100, removed);
        assertNull(map.get(null));
        assertFalse(map.containsKey(null));
        assertEquals(0, map.size());
    }

    @Test
    @DisplayName("Size and isEmpty")
    void testSizeAndIsEmpty() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("one", 1);
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        map.put("two", 2);
        assertEquals(2, map.size());

        map.remove("one");
        assertEquals(1, map.size());

        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    @DisplayName("ContainsValue")
    void testContainsValue() {
        map.put("one", 1);
        map.put("two", 2);

        assertTrue(map.containsValue(1));
        assertTrue(map.containsValue(2));
        assertFalse(map.containsValue(3));
    }

    @Test
    @DisplayName("ContainsValue with null")
    void testContainsValueNull() {
        map.put("key", null);
        assertTrue(map.containsValue(null));
    }

    @Test
    @DisplayName("KeySet")
    void testKeySet() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        Set<String> keys = map.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("one"));
        assertTrue(keys.contains("two"));
        assertTrue(keys.contains("three"));
    }

    @Test
    @DisplayName("EntrySet")
    void testEntrySet() {
        map.put("one", 1);
        map.put("two", 2);

        Set<Map.Entry<String, Integer>> entries = map.entrySet();
        assertEquals(2, entries.size());
    }

    @Test
    @DisplayName("PutAll")
    void testPutAll() {
        CustomHashMap<String, Integer> other = new CustomHashMap<>();
        other.put("a", 1);
        other.put("b", 2);

        map.putAll(other);
        assertEquals(2, map.size());
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
    }

    @Test
    @DisplayName("GetOrDefault")
    void testGetOrDefault() {
        map.put("key", 10);

        assertEquals(10, map.getOrDefault("key", 99));
        assertEquals(99, map.getOrDefault("missing", 99));
    }

    @Test
    @DisplayName("Handle collisions correctly")
    void testCollisionHandling() {
        CustomHashMap<Integer, String> intMap = new CustomHashMap<>(2);

        // These will likely collide in a small bucket array
        intMap.put(1, "one");
        intMap.put(2, "two");
        intMap.put(3, "three");
        intMap.put(4, "four");

        assertEquals("one", intMap.get(1));
        assertEquals("two", intMap.get(2));
        assertEquals("three", intMap.get(3));
        assertEquals("four", intMap.get(4));
        assertEquals(4, intMap.size());
    }

    @Test
    @DisplayName("Resize when threshold reached")
    void testResize() {
        CustomHashMap<Integer, Integer> intMap = new CustomHashMap<>(4);

        // Add enough elements to trigger resize
        for (int i = 0; i < 20; i++) {
            intMap.put(i, i * 10);
        }

        assertEquals(20, intMap.size());

        // Verify all elements are still accessible after resize
        for (int i = 0; i < 20; i++) {
            assertEquals(i * 10, intMap.get(i));
        }
    }

    @Test
    @DisplayName("Clear operation")
    void testClear() {
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("one"));
        assertFalse(map.containsKey("one"));
    }

    @Test
    @DisplayName("Byte keys for Huffman usage")
    void testByteKeys() {
        CustomHashMap<Byte, Integer> byteMap = new CustomHashMap<>();

        byteMap.put((byte) 65, 10);  // 'A'
        byteMap.put((byte) 66, 20);  // 'B'
        byteMap.put((byte) -1, 5);   // Negative byte

        assertEquals(10, byteMap.get((byte) 65));
        assertEquals(20, byteMap.get((byte) 66));
        assertEquals(5, byteMap.get((byte) -1));

        assertTrue(byteMap.containsKey((byte) 65));
        assertTrue(byteMap.containsKey((byte) -1));
        assertFalse(byteMap.containsKey((byte) 67));
    }
}

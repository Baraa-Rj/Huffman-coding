package com.yourcompany.huffman.test;

import com.yourcompany.huffman.util.CustomArrayList;
import com.yourcompany.huffman.util.CustomHashMap;
import com.yourcompany.huffman.util.LogUtils;

/**
 * Test class to verify custom data structure implementations.
 */
public class CustomDataStructuresTest {

    /**
     * Main method to run tests.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        testCustomArrayList();
        testCustomHashMap();
        System.out.println("\nAll tests passed successfully!");
    }
    
    /**
     * Tests the CustomArrayList implementation.
     */
    private static void testCustomArrayList() {
        System.out.println("====== Testing CustomArrayList ======");
        
        // Test empty list
        CustomArrayList<String> list = new CustomArrayList<>();
        assert list.isEmpty() : "New list should be empty";
        assert list.size() == 0 : "New list size should be 0";
        
        // Test adding elements
        list.add("One");
        list.add("Two");
        list.add("Three");
        assert list.size() == 3 : "List size should be 3";
        assert !list.isEmpty() : "List should not be empty";
        assert "One".equals(list.get(0)) : "First element should be 'One'";
        assert "Two".equals(list.get(1)) : "Second element should be 'Two'";
        assert "Three".equals(list.get(2)) : "Third element should be 'Three'";
        
        // Test inserting element
        list.add(1, "OneAndHalf");
        assert list.size() == 4 : "List size should be 4";
        assert "OneAndHalf".equals(list.get(1)) : "Second element should be 'OneAndHalf'";
        assert "Two".equals(list.get(2)) : "Third element should be 'Two'";
        
        // Test setting element
        list.set(3, "NewThree");
        assert "NewThree".equals(list.get(3)) : "Fourth element should be 'NewThree'";
        
        // Test removing element
        String removed = list.remove(1);
        assert "OneAndHalf".equals(removed) : "Removed element should be 'OneAndHalf'";
        assert list.size() == 3 : "List size should be 3";
        assert "Two".equals(list.get(1)) : "Second element should be 'Two'";
        
        // Test removing by value
        boolean wasRemoved = list.remove("Two");
        assert wasRemoved : "Remove by value should return true";
        assert list.size() == 2 : "List size should be 2";
        assert "NewThree".equals(list.get(1)) : "Second element should be 'NewThree'";
        
        // Test contains
        assert list.contains("One") : "List should contain 'One'";
        assert !list.contains("NotInList") : "List should not contain 'NotInList'";
        
        // Test indexOf
        assert list.indexOf("One") == 0 : "Index of 'One' should be 0";
        assert list.indexOf("NewThree") == 1 : "Index of 'NewThree' should be 1";
        assert list.indexOf("NotInList") == -1 : "Index of 'NotInList' should be -1";
        
        // Test clear
        list.clear();
        assert list.isEmpty() : "List should be empty after clear";
        assert list.size() == 0 : "List size should be 0 after clear";
        
        // Test large list (ensure dynamic resizing works)
        for (int i = 0; i < 1000; i++) {
            list.add("Item " + i);
        }
        assert list.size() == 1000 : "List size should be 1000";
        assert "Item 0".equals(list.get(0)) : "First element should be 'Item 0'";
        assert "Item 999".equals(list.get(999)) : "Last element should be 'Item 999'";
        
        // Test iterator
        int count = 0;
        for (String item : list) {
            assert item.equals("Item " + count) : "Item should be 'Item " + count + "'";
            count++;
        }
        assert count == 1000 : "Iterator should have gone through all 1000 items";
        
        System.out.println("CustomArrayList tests passed.");
    }
    
    /**
     * Tests the CustomHashMap implementation.
     */
    private static void testCustomHashMap() {
        System.out.println("\n====== Testing CustomHashMap ======");
        
        // Test empty map
        CustomHashMap<String, Integer> map = new CustomHashMap<>();
        assert map.isEmpty() : "New map should be empty";
        assert map.size() == 0 : "New map size should be 0";
        
        // Test putting elements
        map.put("One", 1);
        map.put("Two", 2);
        map.put("Three", 3);
        assert map.size() == 3 : "Map size should be 3";
        assert !map.isEmpty() : "Map should not be empty";
        assert Integer.valueOf(1).equals(map.get("One")) : "Value for 'One' should be 1";
        assert Integer.valueOf(2).equals(map.get("Two")) : "Value for 'Two' should be 2";
        assert Integer.valueOf(3).equals(map.get("Three")) : "Value for 'Three' should be 3";
        
        // Test updating value
        map.put("One", 11);
        assert Integer.valueOf(11).equals(map.get("One")) : "Value for 'One' should be updated to 11";
        assert map.size() == 3 : "Map size should still be 3";
        
        // Test null key
        map.put(null, 999);
        assert Integer.valueOf(999).equals(map.get(null)) : "Value for null key should be 999";
        assert map.size() == 4 : "Map size should be 4";
        
        // Test containsKey
        assert map.containsKey("Two") : "Map should contain key 'Two'";
        assert !map.containsKey("NotInMap") : "Map should not contain key 'NotInMap'";
        assert map.containsKey(null) : "Map should contain null key";
        
        // Test removing element
        Integer removedValue = map.remove("Two");
        assert Integer.valueOf(2).equals(removedValue) : "Removed value should be 2";
        assert map.size() == 3 : "Map size should be 3";
        assert map.get("Two") == null : "Value for 'Two' should be null after removal";
        
        // Test removing null key
        removedValue = map.remove(null);
        assert Integer.valueOf(999).equals(removedValue) : "Removed value for null key should be 999";
        assert map.size() == 2 : "Map size should be 2";
        assert map.get(null) == null : "Value for null key should be null after removal";
        
        // Test getOrDefault
        assert Integer.valueOf(11).equals(map.getOrDefault("One", 0)) : "GetOrDefault for 'One' should return 11";
        assert Integer.valueOf(0).equals(map.getOrDefault("NotInMap", 0)) : "GetOrDefault for 'NotInMap' should return default value 0";
        
        // Test clear
        map.clear();
        assert map.isEmpty() : "Map should be empty after clear";
        assert map.size() == 0 : "Map size should be 0 after clear";
        
        // Test with many entries (ensure rehashing works)
        for (int i = 0; i < 1000; i++) {
            map.put("Key" + i, i);
        }
        assert map.size() == 1000 : "Map size should be 1000";
        assert Integer.valueOf(123).equals(map.get("Key123")) : "Value for 'Key123' should be 123";
        
        // Test keySet
        int keyCount = 0;
        for (String key : map.keySet()) {
            assert key.startsWith("Key") : "Key should start with 'Key'";
            keyCount++;
        }
        assert keyCount == 1000 : "KeySet should have 1000 keys";
        
        // Test values
        int valueCount = 0;
        int valueSum = 0;
        for (Integer value : map.values()) {
            valueSum += value;
            valueCount++;
        }
        assert valueCount == 1000 : "Values should have 1000 items";
        assert valueSum == 499500 : "Sum of 0 to 999 should be 499500"; // Sum of arithmetic series 0+1+2+...+999
        
        // Test collision handling with hashCode collisions
        CustomHashMap<CollisionKey, String> collisionMap = new CustomHashMap<>();
        collisionMap.put(new CollisionKey("A"), "Value A");
        collisionMap.put(new CollisionKey("B"), "Value B");
        collisionMap.put(new CollisionKey("C"), "Value C");
        
        assert collisionMap.size() == 3 : "Collision map size should be 3";
        assert "Value A".equals(collisionMap.get(new CollisionKey("A"))) : "Should retrieve correct value despite collisions";
        assert "Value B".equals(collisionMap.get(new CollisionKey("B"))) : "Should retrieve correct value despite collisions";
        assert "Value C".equals(collisionMap.get(new CollisionKey("C"))) : "Should retrieve correct value despite collisions";
        
        System.out.println("CustomHashMap tests passed.");
    }
    
    /**
     * Helper class to test hash collisions.
     * All instances return the same hash code, but equals() works correctly.
     */
    private static class CollisionKey {
        private final String value;
        
        public CollisionKey(String value) {
            this.value = value;
        }
        
        @Override
        public int hashCode() {
            return 1; // All instances return the same hash code
        }
        
        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            CollisionKey that = (CollisionKey) obj;
            return value.equals(that.value);
        }
    }
} 
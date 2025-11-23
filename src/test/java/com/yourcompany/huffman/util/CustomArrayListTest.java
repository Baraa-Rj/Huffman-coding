package com.yourcompany.huffman.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CustomArrayList Tests")
class CustomArrayListTest {

    private CustomArrayList<String> list;

    @BeforeEach
    void setUp() {
        list = new CustomArrayList<>();
    }

    @Test
    @DisplayName("Add and get elements")
    void testAddAndGet() {
        list.add("first");
        list.add("second");
        list.add("third");

        assertEquals(3, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));
    }

    @Test
    @DisplayName("Add at specific index")
    void testAddAtIndex() {
        list.add("first");
        list.add("third");
        list.add(1, "second");

        assertEquals(3, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));
    }

    @Test
    @DisplayName("Remove by index")
    void testRemoveByIndex() {
        list.add("first");
        list.add("second");
        list.add("third");

        String removed = list.remove(1);

        assertEquals("second", removed);
        assertEquals(2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("third", list.get(1));
    }

    @Test
    @DisplayName("Remove by object")
    void testRemoveByObject() {
        list.add("first");
        list.add("second");
        list.add("third");

        boolean removed = list.remove("second");

        assertTrue(removed);
        assertEquals(2, list.size());
        assertFalse(list.contains("second"));
    }

    @Test
    @DisplayName("Set element at index")
    void testSet() {
        list.add("first");
        list.add("second");
        list.add("third");

        String old = list.set(1, "NEW");

        assertEquals("second", old);
        assertEquals("NEW", list.get(1));
        assertEquals(3, list.size());
    }

    @Test
    @DisplayName("Contains check")
    void testContains() {
        list.add("apple");
        list.add("banana");

        assertTrue(list.contains("apple"));
        assertTrue(list.contains("banana"));
        assertFalse(list.contains("cherry"));
    }

    @Test
    @DisplayName("IndexOf and lastIndexOf")
    void testIndexOf() {
        list.add("a");
        list.add("b");
        list.add("a");
        list.add("c");

        assertEquals(0, list.indexOf("a"));
        assertEquals(2, list.lastIndexOf("a"));
        assertEquals(1, list.indexOf("b"));
        assertEquals(-1, list.indexOf("z"));
    }

    @Test
    @DisplayName("IsEmpty and size")
    void testIsEmptyAndSize() {
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add("item");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    @DisplayName("Clear operation")
    void testClear() {
        list.add("one");
        list.add("two");
        list.add("three");

        list.clear();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    @DisplayName("Dynamic resizing")
    void testDynamicResizing() {
        // Add more than default capacity (10) to trigger resize
        for (int i = 0; i < 100; i++) {
            list.add("item" + i);
        }

        assertEquals(100, list.size());

        // Verify all elements are accessible
        for (int i = 0; i < 100; i++) {
            assertEquals("item" + i, list.get(i));
        }
    }

    @Test
    @DisplayName("Constructor with initial capacity")
    void testConstructorWithCapacity() {
        CustomArrayList<Integer> intList = new CustomArrayList<>(5);
        assertTrue(intList.isEmpty());

        for (int i = 0; i < 10; i++) {
            intList.add(i);
        }

        assertEquals(10, intList.size());
    }

    @Test
    @DisplayName("Constructor with collection")
    void testConstructorWithCollection() {
        ArrayList<String> source = new ArrayList<>(Arrays.asList("a", "b", "c"));
        CustomArrayList<String> newList = new CustomArrayList<>(source);

        assertEquals(3, newList.size());
        assertEquals("a", newList.get(0));
        assertEquals("b", newList.get(1));
        assertEquals("c", newList.get(2));
    }

    @Test
    @DisplayName("AddAll operation")
    void testAddAll() {
        list.add("first");

        ArrayList<String> toAdd = new ArrayList<>(Arrays.asList("second", "third", "fourth"));
        list.addAll(toAdd);

        assertEquals(4, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("fourth", list.get(3));
    }

    @Test
    @DisplayName("AddAll at index")
    void testAddAllAtIndex() {
        list.add("first");
        list.add("last");

        ArrayList<String> toAdd = new ArrayList<>(Arrays.asList("second", "third"));
        list.addAll(1, toAdd);

        assertEquals(4, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
        assertEquals("third", list.get(2));
        assertEquals("last", list.get(3));
    }

    @Test
    @DisplayName("RemoveAll operation")
    void testRemoveAll() {
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        ArrayList<String> toRemove = new ArrayList<>(Arrays.asList("b", "d"));
        list.removeAll(toRemove);

        assertEquals(2, list.size());
        assertTrue(list.contains("a"));
        assertTrue(list.contains("c"));
        assertFalse(list.contains("b"));
        assertFalse(list.contains("d"));
    }

    @Test
    @DisplayName("RetainAll operation")
    void testRetainAll() {
        list.add("a");
        list.add("b");
        list.add("c");
        list.add("d");

        ArrayList<String> toRetain = new ArrayList<>(Arrays.asList("a", "c"));
        list.retainAll(toRetain);

        assertEquals(2, list.size());
        assertTrue(list.contains("a"));
        assertTrue(list.contains("c"));
        assertFalse(list.contains("b"));
        assertFalse(list.contains("d"));
    }

    @Test
    @DisplayName("Iterator functionality")
    void testIterator() {
        list.add("one");
        list.add("two");
        list.add("three");

        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("one", it.next());
        assertEquals("two", it.next());
        assertEquals("three", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    @DisplayName("ToArray operations")
    void testToArray() {
        list.add("a");
        list.add("b");
        list.add("c");

        Object[] array = list.toArray();
        assertEquals(3, array.length);
        assertEquals("a", array[0]);
        assertEquals("b", array[1]);
        assertEquals("c", array[2]);
    }

    @Test
    @DisplayName("Null elements support")
    void testNullElements() {
        list.add("first");
        list.add(null);
        list.add("third");

        assertEquals(3, list.size());
        assertEquals("first", list.get(0));
        assertNull(list.get(1));
        assertEquals("third", list.get(2));
        assertTrue(list.contains(null));
    }

    @Test
    @DisplayName("IndexOutOfBoundsException for invalid index")
    void testIndexOutOfBounds() {
        list.add("item");

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(5));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(5, "new"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(5));
    }

    @Test
    @DisplayName("SubList operation")
    void testSubList() {
        list.add("0");
        list.add("1");
        list.add("2");
        list.add("3");
        list.add("4");

        var subList = list.subList(1, 4);

        assertEquals(3, subList.size());
        assertEquals("1", subList.get(0));
        assertEquals("2", subList.get(1));
        assertEquals("3", subList.get(2));
    }
}

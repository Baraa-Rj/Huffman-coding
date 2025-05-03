package com.yourcompany.huffman.util;

import java.util.*;
import java.util.function.Consumer;

/**
 * Custom ArrayList implementation from scratch.
 * A dynamic array that grows as needed to accommodate more elements.
 * Implements the List interface for better compatibility.
 * 
 * @param <E> The type of elements in this list
 */
public class CustomArrayList<E> implements List<E>, Iterable<E> {
    
    // Default initial capacity
    private static final int DEFAULT_CAPACITY = 10;
    
    // Shared empty array instance for empty instances
    private static final Object[] EMPTY_ARRAY = {};
    
    // The array buffer that stores the elements
    private Object[] elements;
    
    // The number of elements in this list
    private int size;
    
    /**
     * Constructs an empty list with default capacity.
     */
    public CustomArrayList() {
        this.elements = new Object[DEFAULT_CAPACITY];
        this.size = 0;
    }
    
    /**
     * Constructs an empty list with the specified initial capacity.
     * 
     * @param initialCapacity The initial capacity of the list
     * @throws IllegalArgumentException if the specified initial capacity is negative
     */
    public CustomArrayList(int initialCapacity) {
        if (initialCapacity > 0) {
            this.elements = new Object[initialCapacity];
        } else if (initialCapacity == 0) {
            this.elements = EMPTY_ARRAY;
        } else {
            throw new IllegalArgumentException("Illegal Capacity: " + initialCapacity);
        }
        this.size = 0;
    }
    
    /**
     * Constructs a list containing the elements of the specified collection,
     * in the order they are returned by the collection's iterator.
     * 
     * @param c The collection whose elements are to be placed into this list
     * @throws NullPointerException if the specified collection is null
     */
    public CustomArrayList(Collection<? extends E> c) {
        if (c == null) throw new NullPointerException();
        
        elements = new Object[c.size()];
        size = 0;
        addAll(c);
    }
    
    /**
     * Returns the number of elements in this list.
     * 
     * @return The size of the list
     */
    @Override
    public int size() {
        return size;
    }
    
    /**
     * Returns true if this list contains no elements.
     * 
     * @return true if the list is empty, false otherwise
     */
    @Override
    public boolean isEmpty() {
        return size == 0;
    }
    
    /**
     * Appends the specified element to the end of this list.
     * 
     * @param element The element to be added
     * @return true (as specified by the Collection interface)
     */
    @Override
    public boolean add(E element) {
        ensureCapacity(size + 1);
        elements[size++] = element;
        return true;
    }
    
    /**
     * Inserts the specified element at the specified position in this list.
     * Shifts the element currently at that position (if any) and any subsequent
     * elements to the right.
     * 
     * @param index The index at which to insert the element
     * @param element The element to be inserted
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    @Override
    public void add(int index, E element) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        ensureCapacity(size + 1);
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = element;
        size++;
    }
    
    /**
     * Returns the element at the specified position in this list.
     * 
     * @param index The index of the element to return
     * @return The element at the specified position
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return (E) elements[index];
    }
    
    /**
     * Replaces the element at the specified position in this list with the
     * specified element.
     * 
     * @param index The index of the element to replace
     * @param element The element to be stored at the specified position
     * @return The element previously at the specified position
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        E oldValue = (E) elements[index];
        elements[index] = element;
        return oldValue;
    }
    
    /**
     * Removes the element at the specified position in this list.
     * Shifts any subsequent elements to the left.
     * 
     * @param index The index of the element to be removed
     * @return The element that was removed from the list
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        E oldValue = (E) elements[index];
        
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null; // Clear to let GC do its work
        
        return oldValue;
    }
    
    /**
     * Removes the first occurrence of the specified element from this list,
     * if it is present.
     * 
     * @param o The element to be removed from this list, if present
     * @return true if this list contained the specified element
     */
    @Override
    public boolean remove(Object o) {
        if (o == null) {
            for (int i = 0; i < size; i++) {
                if (elements[i] == null) {
                    fastRemove(i);
                    return true;
                }
            }
        } else {
            for (int i = 0; i < size; i++) {
                if (o.equals(elements[i])) {
                    fastRemove(i);
                    return true;
                }
            }
        }
        return false;
    }
    
    /**
     * Private remove method that skips bounds checking and does not return the removed value.
     */
    private void fastRemove(int index) {
        int numMoved = size - index - 1;
        if (numMoved > 0) {
            System.arraycopy(elements, index + 1, elements, index, numMoved);
        }
        elements[--size] = null; // Clear to let GC do its work
    }
    
    /**
     * Removes all elements from this list. The list will be empty after this call.
     */
    @Override
    public void clear() {
        // Clear to let GC do its work
        for (int i = 0; i < size; i++) {
            elements[i] = null;
        }
        size = 0;
    }
    
    /**
     * Returns true if this list contains the specified element.
     * 
     * @param o The element whose presence in this list is to be tested
     * @return true if this list contains the specified element
     */
    @Override
    public boolean contains(Object o) {
        return indexOf(o) >= 0;
    }
    
    /**
     * Returns the index of the first occurrence of the specified element
     * in this list, or -1 if this list does not contain the element.
     * 
     * @param o The element to search for
     * @return The index of the first occurrence of the specified element in
     *         this list, or -1 if this list does not contain the element
     */
    @Override
    public int indexOf(Object o) {
        if (o == null) {
            for (int i = 0; i < size; i++) {
                if (elements[i] == null) {
                    return i;
                }
            }
        } else {
            for (int i = 0; i < size; i++) {
                if (o.equals(elements[i])) {
                    return i;
                }
            }
        }
        return -1;
    }
    
    /**
     * Returns the index of the last occurrence of the specified element
     * in this list, or -1 if this list does not contain the element.
     */
    @Override
    public int lastIndexOf(Object o) {
        if (o == null) {
            for (int i = size - 1; i >= 0; i--) {
                if (elements[i] == null) {
                    return i;
                }
            }
        } else {
            for (int i = size - 1; i >= 0; i--) {
                if (o.equals(elements[i])) {
                    return i;
                }
            }
        }
        return -1;
    }
    
    /**
     * Returns a view of the portion of this list between the specified
     * fromIndex, inclusive, and toIndex, exclusive.
     */
    @Override
    public List<E> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex) {
            throw new IndexOutOfBoundsException("fromIndex: " + fromIndex + ", toIndex: " + toIndex + ", size: " + size);
        }
        
        CustomArrayList<E> subList = new CustomArrayList<>(toIndex - fromIndex);
        for (int i = fromIndex; i < toIndex; i++) {
            subList.add(get(i));
        }
        return subList;
    }
    
    /**
     * Returns an array containing all of the elements in this list in proper
     * sequence (from first to last element).
     * 
     * @return An array containing all of the elements in this list
     */
    @Override
    public Object[] toArray() {
        return Arrays.copyOf(elements, size);
    }
    
    /**
     * Returns an array containing all of the elements in this list in proper
     * sequence (from first to last element); the runtime type of the returned
     * array is that of the specified array.
     * 
     * @param a The array into which the elements of this list are to be stored,
     *          if it is big enough; otherwise, a new array of the same runtime
     *          type is allocated for this purpose
     * @return An array containing the elements of this list
     */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        if (a.length < size) {
            // Make a new array of a's runtime type, but the list's size
            return (T[]) Arrays.copyOf(elements, size, a.getClass());
        }
        System.arraycopy(elements, 0, a, 0, size);
        if (a.length > size) {
            a[size] = null;
        }
        return a;
    }
    
    /**
     * Increases the capacity of this ArrayList instance, if necessary, to ensure
     * that it can hold at least the number of elements specified by the minimum
     * capacity argument.
     * 
     * @param minCapacity The desired minimum capacity
     */
    private void ensureCapacity(int minCapacity) {
        // If the array is empty, we use DEFAULT_CAPACITY as min capacity
        if (elements == EMPTY_ARRAY) {
            minCapacity = Math.max(DEFAULT_CAPACITY, minCapacity);
        }
        
        // Increase capacity if needed
        if (minCapacity > elements.length) {
            // Calculate new capacity
            int oldCapacity = elements.length;
            int newCapacity = oldCapacity + (oldCapacity >> 1); // 1.5x growth
            
            // Handle overflow
            if (newCapacity <= minCapacity) {
                newCapacity = minCapacity;
            }
            
            // Create a new array and copy elements
            elements = Arrays.copyOf(elements, newCapacity);
        }
    }
    
    /**
     * Returns a string representation of this list.
     * 
     * @return A string representation of this list
     */
    @Override
    public String toString() {
        if (size == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        for (int i = 0; i < size; i++) {
            sb.append(elements[i]);
            if (i < size - 1) {
                sb.append(", ");
            }
        }
        sb.append(']');
        return sb.toString();
    }
    
    /**
     * Appends all of the elements in the specified collection to the end of this list.
     */
    @Override
    public boolean addAll(Collection<? extends E> c) {
        if (c.isEmpty()) return false;
        
        ensureCapacity(size + c.size());
        for (E element : c) {
            add(element);
        }
        return true;
    }
    
    /**
     * Inserts all of the elements in the specified collection into this list at
     * the specified position.
     */
    @Override
    public boolean addAll(int index, Collection<? extends E> c) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        
        if (c.isEmpty()) return false;
        
        ensureCapacity(size + c.size());
        
        // Shift existing elements to make room
        int numMoved = size - index;
        if (numMoved > 0) {
            System.arraycopy(elements, index, elements, index + c.size(), numMoved);
        }
        
        // Insert new elements
        int i = index;
        for (E element : c) {
            elements[i++] = element;
        }
        size += c.size();
        return true;
    }
    
    /**
     * Removes from this list all of its elements that are contained in the
     * specified collection.
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        
        boolean modified = false;
        for (int i = 0; i < size; i++) {
            if (c.contains(elements[i])) {
                fastRemove(i);
                i--; // Adjust index since we shifted elements
                modified = true;
            }
        }
        return modified;
    }
    
    /**
     * Retains only the elements in this list that are contained in the
     * specified collection.
     */
    @Override
    public boolean retainAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        
        boolean modified = false;
        for (int i = 0; i < size; i++) {
            if (!c.contains(elements[i])) {
                fastRemove(i);
                i--; // Adjust index since we shifted elements
                modified = true;
            }
        }
        return modified;
    }
    
    /**
     * Returns true if this list contains all of the elements of the specified collection.
     */
    @Override
    public boolean containsAll(Collection<?> c) {
        if (c == null) throw new NullPointerException();
        
        for (Object e : c) {
            if (!contains(e)) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Returns a list iterator over the elements in this list (in proper sequence).
     */
    @Override
    public ListIterator<E> listIterator() {
        return new CustomListIterator(0);
    }
    
    /**
     * Returns a list iterator over the elements in this list (in proper sequence),
     * starting at the specified position in the list.
     */
    @Override
    public ListIterator<E> listIterator(int index) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
        return new CustomListIterator(index);
    }
    
    /**
     * Returns an iterator over elements of type E.
     * 
     * @return An Iterator over the elements in this list
     */
    @Override
    public Iterator<E> iterator() {
        return new CustomArrayListIterator();
    }
    
    /**
     * Custom iterator implementation for CustomArrayList.
     */
    private class CustomArrayListIterator implements Iterator<E> {
        private int cursor;
        private int lastRet = -1;
        
        public boolean hasNext() {
            return cursor != size;
        }
        
        @SuppressWarnings("unchecked")
        public E next() {
            if (cursor >= size) {
                throw new NoSuchElementException();
            }
            lastRet = cursor;
            return (E) elements[cursor++];
        }
        
        public void remove() {
            if (lastRet < 0) {
                throw new IllegalStateException();
            }
            
            CustomArrayList.this.remove(lastRet);
            cursor = lastRet;
            lastRet = -1;
        }
    }
    
    /**
     * Custom list iterator implementation for CustomArrayList.
     */
    private class CustomListIterator implements ListIterator<E> {
        private int cursor;
        private int lastRet = -1;
        
        CustomListIterator(int index) {
            cursor = index;
        }
        
        public boolean hasNext() {
            return cursor != size;
        }
        
        @SuppressWarnings("unchecked")
        public E next() {
            if (cursor >= size) {
                throw new NoSuchElementException();
            }
            lastRet = cursor;
            return (E) elements[cursor++];
        }
        
        public boolean hasPrevious() {
            return cursor != 0;
        }
        
        @SuppressWarnings("unchecked")
        public E previous() {
            if (cursor == 0) {
                throw new NoSuchElementException();
            }
            lastRet = --cursor;
            return (E) elements[lastRet];
        }
        
        public int nextIndex() {
            return cursor;
        }
        
        public int previousIndex() {
            return cursor - 1;
        }
        
        public void remove() {
            if (lastRet < 0) {
                throw new IllegalStateException();
            }
            
            CustomArrayList.this.remove(lastRet);
            if (lastRet < cursor) {
                cursor--;
            }
            lastRet = -1;
        }
        
        public void set(E e) {
            if (lastRet < 0) {
                throw new IllegalStateException();
            }
            
            CustomArrayList.this.set(lastRet, e);
        }
        
        public void add(E e) {
            CustomArrayList.this.add(cursor++, e);
            lastRet = -1;
        }
        
        @Override
        public void forEachRemaining(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            while (cursor < size) {
                @SuppressWarnings("unchecked")
                E e = (E) elements[cursor++];
                action.accept(e);
                lastRet = cursor - 1;
            }
        }
    }
} 
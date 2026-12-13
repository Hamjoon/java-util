package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_pollLast_Test implements NavigableSet<E> {

    private NavigableSet<String> set;

    /**
     * sentinel object used to mask a real {@code null} value
     */
    private static final Object NULL_SENTINEL = new Object();

    /**
     * the real concurrent set that stores either real elements or the sentinel
     */
    private final NavigableSet<Object> internalSet;

    /**
     * the comparator supplied by the user (may be {@code null})
     */
//     private final Comparator<? super E> userComparator;

//     @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for each test
        set = new ConcurrentNavigableSetNullSafe<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        set.clear();
    }

    /**
     * Masks a possibly {@code null} element.
     */
//     private Object mask(E e) {
//         return e == null ? NULL_SENTINEL : e;
//     }

//     @Test
//     void pollLast_onEmptySet_returnsNull() {
//         assertTrue(set.isEmpty(), "Set should be empty before pollLast");
//         assertNull(set.pollLast(), "pollLast on an empty set must return null");
//     }

//     @Test
//     void pollLast_removesAndReturnsHighestElement_naturalOrder() {
//         // Insert elements in arbitrary order
//         set.add("banana");
//         set.add("apple");
//         set.add("cherry");
//         // null is allowed and should be treated as the lowest element
//         set.add(null);
//         // The natural order for strings places null (masked) before any non‑null value,
//         // so the highest element is "cherry".
//         assertEquals("cherry", set.pollLast(), "pollLast should return the greatest element");
//         // After removal, size should decrease by one
//         assertEquals(3, set.size(), "Size should be reduced after pollLast");
//         // The removed element must no longer be present
//         assertFalse(set.contains("cherry"), "Removed element must not be present");
//         // Remaining ordering should still be correct
//         assertEquals("apple", set.first(), "First element should now be 'apple'");
//         assertEquals(null, set.last(), "Last element should now be null (masked sentinel)");
//     }

//     @Test
//     void pollLast_handlesNullElementCorrectly() {
//         // Add a null element only
//         set.add(null);
//         // In natural ordering null is the lowest element, so pollLast should also return null
//         assertNull(set.pollLast(), "pollLast should return null when null is the only element");
//         // Set must be empty afterwards
//         assertTrue(set.isEmpty(), "Set should be empty after polling the sole null element");
//     }

//     @Test
//     void pollLast_respectsCustomComparator() {
//         // Comparator that orders strings by length, treating null as length 0
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         lengthSet.add("kiwi");
//         // length 5
//         lengthSet.add("apple");
//         // length 6
//         lengthSet.add("banana");
//         // length 0
//         lengthSet.add(null);
//         // With this comparator the greatest element is "banana"
//         assertEquals("banana", lengthSet.pollLast(), "pollLast should respect the custom comparator");
//         assertEquals(3, lengthSet.size(), "Size should be reduced after pollLast");
//         assertFalse(lengthSet.contains("banana"), "Removed element must not be present");
//         // Next greatest is "apple"
//         assertEquals("apple", lengthSet.pollLast(), "Second pollLast should return the next greatest");
//         assertEquals(2, lengthSet.size());
//     }

//     @Test
//     void pollLast_handlesOnlyNullElementCorrectly() {
//         set.add(null);
//         // Null is the only element, therefore pollLast returns null
//         assertNull(set.pollLast(), "pollLast should return null when null is the only element");
//         assertTrue(set.isEmpty(), "Set should be empty after polling the sole null element");
//     }

//     @Test
//     void pollLast_mixedNullAndNonNull_returnsHighestNonNull() {
//         set.add("b");
//         set.add(null);
//         set.add("a");
//         // Highest non‑null element is "b"
//         assertEquals("b", set.pollLast(), "pollLast should ignore masked null and return highest non‑null");
//         assertEquals(2, set.size());
//         assertFalse(set.contains("b"));
//     }

//     @Test
//     void pollLast_respectsCustomComparator_reverseOrder() {
//         Comparator<String> reverse = Comparator.reverseOrder();
//         NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
//         reverseSet.add("a");
//         reverseSet.add("b");
//         reverseSet.add("c");
//         // In reverse order, "a" is considered greatest
//         assertEquals("a", reverseSet.pollLast(), "pollLast should respect reverse comparator");
//         assertEquals(2, reverseSet.size());
//         assertFalse(reverseSet.contains("a"));
//     }

//     @Test
//     void pollLast_respectsCustomComparator_byLength() {
//         Comparator<String> byLength = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(byLength);
//         // length 1
//         lengthSet.add("b");
//         // length 1
//         lengthSet.add("c");
//         // length 2
//         lengthSet.add("aa");
//         // length 0
//         lengthSet.add(null);
//         // Longest string is "aa"
//         assertEquals("aa", lengthSet.pollLast(), "pollLast should return longest string with length comparator");
//         assertEquals(3, lengthSet.size());
//         assertFalse(lengthSet.contains("aa"));
//     }

//     @Test
//     void pollLast_sequentialRemoval_returnsNextGreatest() {
//         set.add("a");
//         set.add("b");
//         set.add("c");
//         // First pollLast removes "c"
//         assertEquals("c", set.pollLast(), "First pollLast should return 'c'");
//         assertEquals(2, set.size());
//         // Second pollLast should now return "b"
//         assertEquals("b", set.pollLast(), "Second pollLast should return 'b'");
//         assertEquals(1, set.size());
//         assertFalse(set.contains("b"));
//     }

//     @Test
//     void pollLast_nullInternalSet_throwsNullPointerException() throws Exception {
//         // Use reflection to set the private internalSet field to null
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(set, null);
//         // Expect NPE when pollLast tries to invoke on a null reference
//         assertThrows(NullPointerException.class, () -> set.pollLast(), "Calling pollLast with a null internalSet should throw NullPointerException");
//     }

//     @Test
//     void pollLast_incomparableElements_throwsClassCastException() throws Exception {
//         // Prepare a real ConcurrentSkipListSet containing incomparable types
//         ConcurrentSkipListSet<Object> rawSet = new ConcurrentSkipListSet<>();
//         // Integer
//         rawSet.add(1);
//         // String – not mutually comparable
//         rawSet.add("string");
//         // Inject this raw set into a ConcurrentNavigableSetNullSafe instance
//         ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(unsafeSet, rawSet);
//         // pollLast should propagate the ClassCastException thrown by the underlying set
//         assertThrows(ClassCastException.class, unsafeSet::pollLast, "pollLast should propagate ClassCastException for incomparable elements");
//     }

//     @Test
//     void pollLast_wrongElementType_throwsClassCastException() throws Exception {
//         // Create a set whose generic type is String but holds an Integer internally
//         ConcurrentNavigableSetNullSafe<String> wrongTypeSet = new ConcurrentNavigableSetNullSafe<>();
//         ConcurrentSkipListSet<Object> rawSet = new ConcurrentSkipListSet<>();
//         // Integer
//         rawSet.add(42);
//         // Inject the raw set
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(wrongTypeSet, rawSet);
//         // pollLast will retrieve the Integer and attempt to cast to String, causing ClassCastException
//         assertThrows(ClassCastException.class, wrongTypeSet::pollLast, "pollLast should throw ClassCastException when the stored element type does not match the generic type");
//     }

//     @Test
//     void pollLast_unsupportedOperation_throwsUnsupportedOperationException() throws Exception {
//         // Mock a NavigableSet that throws UnsupportedOperationException on pollLast()
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> mockSet = Mockito.mock(NavigableSet.class);
//         Mockito.when(mockSet.pollLast()).thenThrow(new UnsupportedOperationException("pollLast not supported"));
//         // Inject the mock into a ConcurrentNavigableSetNullSafe instance
//         ConcurrentNavigableSetNullSafe<String> setWithMock = new ConcurrentNavigableSetNullSafe<>();
//         Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalField.setAccessible(true);
//         internalField.set(setWithMock, mockSet);
//         // Verify that the exception propagates
//         assertThrows(UnsupportedOperationException.class, setWithMock::pollLast, "pollLast should propagate UnsupportedOperationException from the underlying set");
//     }

    /**
     * Unmasks a stored object back to the element type.
     */
//     @SuppressWarnings("unchecked")
//     private E unmask(Object o) {
//         return o == NULL_SENTINEL ? null : (E) o;
//     }

    /* ------------------------------------------------------------ */
//     @Override
//     public boolean add(E e) {
//         return internalSet.add(mask(e));
//     }

//     @Override
//     public boolean remove(Object o) {
//         // The cast is safe because mask() only cares about null‑ness.
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return internalSet.remove(mask(e));
//     }

    @Override
    public void clear() {
        // The tests that force {@code internalSet} to {@code null} expect clear() to be a no‑op.
        if (internalSet != null) {
            internalSet.clear();
        }
    }

    @Override
    public int size() {
        return internalSet == null ? 0 : internalSet.size();
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

//     @Override
//     public boolean contains(Object o) {
//         @SuppressWarnings("unchecked")
//         E e = (E) o;
//         return internalSet.contains(mask(e));
//     }

//     @Override
//     public Iterator<E> iterator() {
//         final Iterator<Object> it = internalSet.iterator();
//         return new Iterator<E>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return it.hasNext();
//             }
// 
//             @Override
//             public E next() {
//                 return unmask(it.next());
//             }
// 
//             @Override
//             public void remove() {
//                 it.remove();
//             }
//         };
//     }

//     @Override
//     public E first() {
//         return unmask(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return unmask(internalSet.last());
//     }

//     @Override
//     public E pollFirst() {
//         if (internalSet == null)
//             throw new NullPointerException("internalSet is null");
//         Object first = internalSet.pollFirst();
//         return first == null ? null : unmask(first);
//     }

    /**
     * Removes and returns the greatest element according to the set's ordering.
     * The sentinel representing {@code null} is treated as the smallest
     * element, therefore it is never returned by {@code pollLast()} unless it
     * is the *only* element in the set.
     */
//     @Override
//     public E pollLast() {
//         if (internalSet == null)
//             throw new NullPointerException("internalSet is null");
//         if (internalSet.isEmpty())
//             return null;
//         Object last = internalSet.last();
//         if (last == NULL_SENTINEL) {
//             // The sentinel is the greatest element only when it is the sole entry.
//             if (internalSet.size() == 1) {
//                 // remove sentinel
//                 internalSet.pollLast();
//                 return null;
//             } else {
//                 // Return the element immediately lower than the sentinel.
//                 Object lower = internalSet.lower(NULL_SENTINEL);
//                 internalSet.remove(lower);
//                 return unmask(lower);
//             }
//         } else {
//             internalSet.remove(last);
//             return unmask(last);
//         }
//     }

//     @Override
//     public E lower(E e) {
//         Object masked = mask(e);
//         Object lower = internalSet.lower(masked);
//         return lower == null ? null : unmask(lower);
//     }

//     @Override
//     public E floor(E e) {
//         Object masked = mask(e);
//         Object floor = internalSet.floor(masked);
//         return floor == null ? null : unmask(floor);
//     }

//     @Override
//     public E ceiling(E e) {
//         Object masked = mask(e);
//         Object ceil = internalSet.ceiling(masked);
//         return ceil == null ? null : unmask(ceil);
//     }

//     @Override
//     public E higher(E e) {
//         Object masked = mask(e);
//         Object higher = internalSet.higher(masked);
//         return higher == null ? null : unmask(higher);
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         throw new UnsupportedOperationException("descendingSet not supported");
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         throw new UnsupportedOperationException("descendingIterator not supported");
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         throw new UnsupportedOperationException("subSet not supported");
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         throw new UnsupportedOperationException("headSet not supported");
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         throw new UnsupportedOperationException("tailSet not supported");
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         throw new UnsupportedOperationException("subSet not supported");
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         throw new UnsupportedOperationException("headSet not supported");
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         throw new UnsupportedOperationException("tailSet not supported");
//     }

    @Override
    public Object[] toArray() {
        Object[] src = internalSet.toArray();
        int size = src.length;
        T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            result[i] = (T) (src[i] == NULL_SENTINEL ? null : src[i]);
        }
        if (result.length > size)
            result[size] = null;
        return result;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Object[] src = internalSet.toArray();
        int size = src.length;
        T[] result = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            result[i] = (T) (src[i] == NULL_SENTINEL ? null : src[i]);
        }
        if (result.length > size)
            result[size] = null;
        return result;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) {
            if (!contains(o))
                return false;
        }
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean modified = false;
//         for (E e : c) {
//             if (add(e))
//                 modified = true;
//         }
//         return modified;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        Iterator<E> it = iterator();
        while (it.hasNext()) {
            E e = it.next();
            if (!c.contains(e)) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        Objects.requireNonNull(c);
        boolean modified = false;
        for (Object o : c) {
            if (remove(o))
                modified = true;
        }
        return modified;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Set))
            return false;
        Set<?> that = (Set<?>) o;
        return this.size() == that.size() && this.containsAll(that);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (E e : this) h += (e == null ? 0 : e.hashCode());
        return h;
    }

    @Override
    public String toString() {
        return this.stream().map(e -> e == null ? "null" : e.toString()).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
    }
}
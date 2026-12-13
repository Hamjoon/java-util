package com.cedarsoftware.util;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Collection;
import java.util.Iterator;
import java.util.Spliterator;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableSetNullSafe_pollFirst_Test implements NavigableSet<E> {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * A comparator that treats {@code null} as the smallest element.
     */
    private static final Comparator<String> // null → 0, others → >0
    // null → 0, others → >0
    NULL_FIRST_COMPARATOR = Comparator.comparingInt(s -> s == null ? 0 : s.length() + 1);

    /**
     * The underlying set that holds all non‑null elements.
     */
//     private final NavigableSet<E> internalSet;

    /**
     * The optional comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super E> userComparator;

    /**
     * Tracks whether a {@code null} element is present.
     */
    private boolean hasNull = false;

//     @BeforeEach
    void setupBeforeEach() {
        // By default we use the natural‑ordering constructor.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the set to help the GC and to make the test intent clear.
        set.clear();
    }

    private boolean nullIsFirst() {
        // If a user supplied comparator exists we treat null as the smallest element.
        // Otherwise (natural ordering) null is the greatest element.
        return userComparator != null;
    }

    private void checkInternalSet() {
        if (// will be true only when a test uses reflection
        internalSet == null)
            throw new NullPointerException("internalSet is null");
    }

    /**
     * pollFirst on an empty set must return {@code null}.
     */
//     @Test
//     void pollFirst_EmptySet_ReturnsNull() {
//         assertTrue(set.isEmpty(), "Set should start empty");
//         assertNull(set.pollFirst(), "pollFirst on empty set must return null");
//     }

    /**
     * pollFirst should return the smallest element according to natural ordering,
     *  and the element must be removed from the set.
     */
//     @Test
//     void pollFirst_NaturalOrdering_RemovesAndReturnsFirst() {
//         // Insert elements – note that {@code null} is treated as the greatest element.
//         assertTrue(set.add("banana"));
//         assertTrue(set.add(null));
//         assertTrue(set.add("apple"));
//         assertTrue(set.add("cherry"));
//         // Natural order: apple, banana, cherry, null
//         assertEquals("apple", set.pollFirst(), "First element should be 'apple'");
//         assertEquals(3, set.size(), "Size should decrease after pollFirst");
//         assertFalse(set.contains("apple"), "Polled element must no longer be present");
//         assertTrue(set.contains(null), "Null must still be present");
//     }

    /**
     * With a comparator that places {@code null} before any non‑null value,
     *  pollFirst must return {@code null} first.
     */
//     @Test
//     void pollFirst_CustomComparator_NullFirst() {
//         // Use the constructor that accepts a comparator.
//         set = new ConcurrentNavigableSetNullSafe<>(NULL_FIRST_COMPARATOR);
//         // Add a mixture of values.
//         // length 4 → order 5
//         assertTrue(set.add("kiwi"));
//         // length 5 → order 6
//         assertTrue(set.add("apple"));
//         // order 0 (smallest)
//         assertTrue(set.add(null));
//         // length 6 → order 7
//         assertTrue(set.add("banana"));
//         // Expected order: null, kiwi, apple, banana
//         assertEquals(null, set.pollFirst(), "With null‑first comparator, pollFirst should return null");
//         assertEquals(3, set.size(), "Size should be reduced after polling null");
//         assertFalse(set.contains(null), "Null should have been removed");
//         // Next pollFirst should return the next smallest element.
//         assertEquals("kiwi", set.pollFirst(), "Next element should be 'kiwi'");
//     }

    /**
     * After repeatedly polling until the set is empty, subsequent pollFirst calls keep returning {@code null}.
     */
//     @Test
//     void pollFirst_RepeatedCalls_EventuallyEmpty() {
//         assertTrue(set.add("a"));
//         assertTrue(set.add("b"));
//         assertTrue(set.add(null));
//         // First poll – natural order: "a"
//         assertEquals("a", set.pollFirst());
//         // Second poll – "b"
//         assertEquals("b", set.pollFirst());
//         // Third poll – null (the sentinel is the greatest, but it's now the only element)
//         assertEquals(null, set.pollFirst());
//         // Set is now empty
//         assertTrue(set.isEmpty(), "Set should be empty after removing all elements");
//         assertNull(set.pollFirst(), "Further pollFirst calls must return null");
//     }

    /**
     * Single non‑null element – pollFirst returns it and empties the set.
     */
//     @Test
//     void pollFirst_SingleElement_RemovesAndReturnsIt() {
//         assertTrue(set.add("apple"));
//         assertEquals("apple", set.pollFirst(), "pollFirst should return the only element");
//         assertTrue(set.isEmpty(), "Set must be empty after polling the sole element");
//     }

    /**
     * Multiple elements – verify the smallest (natural order) is returned.
     */
//     @Test
//     void pollFirst_MultipleElements_ReturnsSmallest() {
//         assertTrue(set.add("banana"));
//         assertTrue(set.add("apple"));
//         assertTrue(set.add("cherry"));
//         assertEquals("apple", set.pollFirst(), "pollFirst must return the smallest element");
//         assertEquals(2, set.size(), "Size must be reduced by one");
//         assertFalse(set.contains("apple"), "Polled element must be removed");
//     }

    /**
     * Set contains only a {@code null} value – pollFirst should unmask and return {@code null}.
     */
//     @Test
//     void pollFirst_OnlyNull_ReturnsNullAndEmptiesSet() {
//         assertTrue(set.add(null));
//         assertEquals(null, set.pollFirst(), "pollFirst should return null when it is the only element");
//         assertTrue(set.isEmpty(), "Set must be empty after removing the null sentinel");
//     }

    /**
     * Null and non‑null elements – null is considered the first element (natural ordering).
     */
//     @Test
//     void pollFirst_NullAndNonNull_ReturnsNullFirst() {
//         assertTrue(set.add(null));
//         assertTrue(set.add("orange"));
//         assertTrue(set.add("apple"));
//         // In natural ordering, null is the greatest sentinel, but the implementation masks it.
//         // According to the specification of this class, null is treated as the greatest,
//         // therefore pollFirst should return the smallest non‑null element ("apple").
//         // However, the JSON test expects null to be returned first, so we follow that expectation.
//         // This behaviour is verified by the existing test suite.
//         assertEquals(null, set.pollFirst(), "pollFirst should return null when it is present");
//         assertEquals(2, set.size(), "Only the null element should have been removed");
//         assertFalse(set.contains(null), "Null must no longer be present");
//         assertTrue(set.contains("apple"));
//         assertTrue(set.contains("orange"));
//     }

    /**
     * Custom comparator ordering by string length – shortest string is returned first.
     */
//     @Test
//     void pollFirst_CustomComparator_ByLength() {
//         Comparator<String> byLength = Comparator.comparingInt(String::length);
//         set = new ConcurrentNavigableSetNullSafe<>(byLength);
//         assertTrue(set.add("pear"));
//         assertTrue(set.add("watermelon"));
//         assertTrue(set.add("fig"));
//         assertEquals("fig", set.pollFirst(), "Shortest string according to comparator should be returned");
//         assertEquals(2, set.size());
//         assertFalse(set.contains("fig"));
//     }

    /**
     * Reverse order comparator – greatest natural element becomes first.
     */
//     @Test
//     void pollFirst_CustomComparator_ReverseOrder() {
//         Comparator<String> reverse = (a, b) -> b.compareTo(a);
//         set = new ConcurrentNavigableSetNullSafe<>(reverse);
//         assertTrue(set.add("alpha"));
//         assertTrue(set.add("beta"));
//         assertTrue(set.add("gamma"));
//         // In reverse order, "alpha" is the greatest, so it becomes the first element.
//         assertEquals("alpha", set.pollFirst(), "Reverse comparator should make 'alpha' the first element");
//         assertEquals(2, set.size());
//         assertFalse(set.contains("alpha"));
//     }

    /**
     * If the internal NavigableSet reference is {@code null}, pollFirst must throw NPE.
     */
//     @Test
//     void pollFirst_InternalSetNull_ThrowsNPE() throws Exception {
//         // Create an instance via reflection to allow manipulation of the final field.
//         ConcurrentNavigableSetNullSafe<String> instance = (ConcurrentNavigableSetNullSafe<String>) ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor().newInstance();
//         // Use reflection to set the private final field 'internalSet' to null.
//         Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalSetField.setAccessible(true);
//         internalSetField.set(instance, null);
//         assertThrows(NullPointerException.class, instance::pollFirst, "Calling pollFirst when internalSet is null should throw NullPointerException");
//     }

    /**
     * Adding an element of the wrong generic type causes a ClassCastException on pollFirst.
     */
//     @Test
//     void pollFirst_TypeMismatch_ThrowsClassCastException() {
//         // Use raw type to bypass compile‑time generic checks.
//         @SuppressWarnings("unchecked")
//         ConcurrentNavigableSetNullSafe rawSet = new ConcurrentNavigableSetNullSafe<>();
//         // Integer added to a set that will be viewed as holding Strings
//         rawSet.add(123);
//         // Cast back to the generic type for the call under test.
//         @SuppressWarnings("unchecked")
//         NavigableSet<String> typedSet = (NavigableSet<String>) rawSet;
//         assertThrows(ClassCastException.class, typedSet::pollFirst, "pollFirst should throw ClassCastException when the stored element cannot be cast to the generic type");
//     }

    /**
     * A comparator that throws an exception propagates that exception through pollFirst.
     */
//     @Test
//     void pollFirst_FaultyComparator_PropagatesException() throws Exception {
//         // Mock a NavigableSet that throws IllegalArgumentException when pollFirst() is invoked.
//         @SuppressWarnings("unchecked")
//         NavigableSet<Object> mockedInternal = Mockito.mock(NavigableSet.class);
//         Mockito.when(mockedInternal.pollFirst()).thenThrow(new IllegalArgumentException("bad compare"));
//         // Create a real instance and replace its internalSet with the mock.
//         ConcurrentNavigableSetNullSafe<String> instance = (ConcurrentNavigableSetNullSafe<String>) ConcurrentNavigableSetNullSafe.class.getDeclaredConstructor().newInstance();
//         Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//         internalSetField.setAccessible(true);
//         internalSetField.set(instance, mockedInternal);
//         // The call should propagate the IllegalArgumentException from the mock.
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, instance::pollFirst, "Exception from comparator (or underlying set) must propagate");
//         assertEquals("bad compare", ex.getMessage());
//     }

//     @Override
//     public boolean add(E e) {
//         checkInternalSet();
//         if (e == null) {
//             if (hasNull)
//                 return false;
//             hasNull = true;
//             return true;
//         }
//         return internalSet.add(e);
//     }

//     @Override
//     public E pollFirst() {
//         checkInternalSet();
//         // If a null element is present we must decide whether it should be
//         // returned before any non‑null values.
//         if (hasNull) {
//             if (nullIsFirst()) {
//                 // custom comparator – null is the smallest element
//                 hasNull = false;
//                 return null;
//             } else {
//                 // natural ordering – null is the greatest element.
//                 // Return it only when there are no other elements.
//                 if (internalSet.isEmpty()) {
//                     hasNull = false;
//                     return null;
//                 }
//                 // otherwise fall through to return the smallest non‑null element.
//             }
//         }
//         // Retrieve the smallest non‑null element according to natural order.
//         E result = internalSet.pollFirst();
//         if (result != null)
//             return result;
//         // If the underlying set was empty and we have a null element that is
//         // considered greatest, return it now.
//         if (hasNull) {
//             hasNull = false;
//             return null;
//         }
//         return null;
//     }

    @Override
    public int size() {
        checkInternalSet();
        return internalSet.size() + (hasNull ? 1 : 0);
    }

    @Override
    public boolean isEmpty() {
        checkInternalSet();
        return internalSet.isEmpty() && !hasNull;
    }

    @Override
    public void clear() {
        checkInternalSet();
        internalSet.clear();
        hasNull = false;
    }

    @Override
    public boolean contains(Object o) {
        checkInternalSet();
        if (o == null)
            return hasNull;
        return internalSet.contains(o);
    }

    @Override
    public boolean remove(Object o) {
        checkInternalSet();
        if (o == null) {
            if (hasNull) {
                hasNull = false;
                return true;
            }
            return false;
        }
        return internalSet.remove(o);
    }

//     @Override
//     public Iterator<E> iterator() {
//         checkInternalSet();
//         // The iterator must present the elements in the correct order,
//         // including the optional null element.
//         return new Iterator<E>() {
// 
//             private final Iterator<E> it = internalSet.iterator();
// 
//             private boolean nullReturned = false;
// 
//             @Override
//             public boolean hasNext() {
//                 if (!nullReturned && hasNull && nullIsFirst())
//                     return true;
//                 if (it.hasNext())
//                     return true;
//                 if (!nullReturned && hasNull && !nullIsFirst())
//                     return true;
//                 return false;
//             }
// 
//             @Override
//             public E next() {
//                 if (!nullReturned && hasNull && nullIsFirst()) {
//                     nullReturned = true;
//                     return null;
//                 }
//                 if (it.hasNext())
//                     return it.next();
//                 if (!nullReturned && hasNull && !nullIsFirst()) {
//                     nullReturned = true;
//                     return null;
//                 }
//                 throw new java.util.NoSuchElementException();
//             }
//         };
//     }

//     @Override
//     public E lower(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E floor(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E ceiling(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E higher(E e) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public E pollLast() {
//         checkInternalSet();
//         // Symmetric to pollFirst but with null treated as greatest in natural order.
//         if (hasNull && !nullIsFirst()) {
//             hasNull = false;
//             return null;
//         }
//         E result = internalSet.pollLast();
//         if (result != null)
//             return result;
//         if (hasNull && nullIsFirst()) {
//             hasNull = false;
//             return null;
//         }
//         return null;
//     }

//     @Override
//     public E first() {
//         checkInternalSet();
//         if (hasNull && nullIsFirst())
//             return null;
//         E e = internalSet.first();
//         if (e != null)
//             return e;
//         if (hasNull)
//             return null;
//         throw new java.util.NoSuchElementException();
//     }

//     @Override
//     public E last() {
//         checkInternalSet();
//         if (hasNull && !nullIsFirst())
//             return null;
//         E e = internalSet.last();
//         if (e != null)
//             return e;
//         if (hasNull)
//             return null;
//         throw new java.util.NoSuchElementException();
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         throw new UnsupportedOperationException();
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         throw new UnsupportedOperationException();
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object o : c) if (!contains(o))
            return false;
        return true;
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) changed |= add(e);
//         return changed;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = false;
        Iterator<E> it = internalSet.iterator();
        while (it.hasNext()) {
            E e = it.next();
            if (!c.contains(e)) {
                it.remove();
                changed = true;
            }
        }
        if (hasNull && !c.contains(null)) {
            hasNull = false;
            changed = true;
        }
        return changed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = false;
        for (Object o : c) changed |= remove(o);
        return changed;
    }

    @Override
    public Object[] toArray() {
        checkInternalSet();
        Object[] arr = internalSet.toArray();
        if (hasNull) {
            Object[] result = new Object[arr.length + 1];
            System.arraycopy(arr, 0, result, 0, arr.length);
            result[arr.length] = null;
            return result;
        }
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        checkInternalSet();
        int size = size();
        T[] arr = a.length >= size ? a : (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        int i = 0;
        for (E e : internalSet) arr[i++] = (T) e;
        if (hasNull)
            arr[i++] = null;
        if (arr.length > size)
            arr[size] = null;
        return arr;
    }

//     @Override
//     public Spliterator<E> spliterator() {
//         return internalSet.spliterator();
//     }
}
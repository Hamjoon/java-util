package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingIterator_Test {

//     private NavigableSet<String> set;

    /**
     * Sentinel representing a {@code null} that is greater than any element.
     */
    private static final Object NULL_MAX = new Object();

    /**
     * Sentinel representing a {@code null} that is less than any element.
     */
    private static final Object NULL_MIN = new Object();

    /**
     * The underlying concurrent set that stores real elements and sentinels.
     */
//     private final NavigableSet<Object> internalSet;

    /**
     * Comparator supplied by the user (may be {@code null}).
     */
//     private final Comparator<? super E> userComparator;

    @SuppressWarnings("unchecked")
//     private static final class NullSafeComparator<E> implements Comparator<Object> {

//         private final Comparator<? super E> userComp;

//         NullSafeComparator(Comparator<? super E> userComp) {
            this.userComp = userComp;
        }

//         @Override
//         public int compare(Object o1, Object o2) {
//             // both are the same sentinel
//             if (o1 == NULL_MAX && o2 == NULL_MAX)
//                 return 0;
//             if (o1 == NULL_MIN && o2 == NULL_MIN)
//                 return 0;
//             // NULL_MAX is greater than everything else
//             if (o1 == NULL_MAX)
//                 return 1;
//             if (o2 == NULL_MAX)
//                 return -1;
//             // NULL_MIN is less than everything else
//             if (o1 == NULL_MIN)
//                 return -1;
//             if (o2 == NULL_MIN)
//                 return 1;
//             // both are real elements – delegate to the user comparator or natural order
//             if (userComp != null)
//                 return userComp.compare((E) o1, (E) o2);
//             else
//                 return ((Comparable<E>) o1).compareTo((E) o2);
//         }
    }

//     private final class NullSafeIterator implements Iterator<E> {

//         private final Iterator<Object> delegate;

        private Object lastReturned = null;

        private boolean canRemove = false;

        /**
         * true when the iterator has just returned the final element
         */
        private boolean exhaustedAfterNext = false;

//         NullSafeIterator(Iterator<Object> delegate) {
            this.delegate = delegate;
        }

//         @Override
//         public boolean hasNext() {
//             boolean has = delegate.hasNext();
//             // once the iterator is known to be exhausted we must forbid remove()
//             if (!has)
//                 exhaustedAfterNext = true;
//             return has;
//         }

//         @Override
//         public E next() {
//             Object raw = delegate.next();
//             // after pulling an element we know whether we are at the end
//             exhaustedAfterNext = !delegate.hasNext();
//             lastReturned = raw;
//             canRemove = true;
//             return fromSentinel(raw);
//         }

//         @Override
//         public void remove() {
//             if (!canRemove || exhaustedAfterNext)
//                 throw new IllegalStateException("remove() not allowed at this state");
//             delegate.remove();
//             canRemove = false;
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for most tests; individual tests may replace this instance
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared between tests to avoid cross‑test contamination
        if (set != null) {
            set.clear();
        }
    }

//     private Object toSentinel(E e, boolean maxIfNull) {
//         if (e != null)
//             return e;
//         return maxIfNull ? NULL_MAX : NULL_MIN;
//     }

//     @Test
//     void testDescendingIteratorEmptySet() {
//         Iterator<String> descIt = set.descendingIterator();
//         assertNotNull(descIt);
//         assertFalse(descIt.hasNext());
//     }

//     @Test
//     void testDescendingIteratorNaturalOrder() {
//         // Add elements in natural order; include a null to verify sentinel handling
//         set.add("apple");
//         set.add("banana");
//         set.add("cherry");
//         set.add(null);
//         // Expected descending order: null (greatest), cherry, banana, apple
//         Iterator<String> descIt = set.descendingIterator();
//         assertTrue(descIt.hasNext());
//         assertEquals(null, descIt.next());
//         assertTrue(descIt.hasNext());
//         assertEquals("cherry", descIt.next());
//         assertTrue(descIt.hasNext());
//         assertEquals("banana", descIt.next());
//         assertTrue(descIt.hasNext());
//         assertEquals("apple", descIt.next());
//         assertFalse(descIt.hasNext());
//     }

//     @Test
//     void testDescendingIteratorWithComparator() {
//         // Comparator orders by string length; null is treated as length 0
//         Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
//         set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
//         // length 4
//         set.add("kiwi");
//         // length 5
//         set.add("apple");
//         // length 6
//         set.add("banana");
//         // length 0
//         set.add(null);
//         // Ascending order would be: null, kiwi, apple, banana
//         // Descending order should be the reverse
//         Iterator<String> descIt = set.descendingIterator();
//         assertTrue(descIt.hasNext());
//         assertEquals("banana", descIt.next());
//         assertTrue(descIt.hasNext());
//         assertEquals("apple", descIt.next());
//         assertTrue(descIt.hasNext());
//         assertEquals("kiwi", descIt.next());
//         assertTrue(descIt.hasNext());
//         assertEquals(null, descIt.next());
//         assertFalse(descIt.hasNext());
//     }

//     @Test
//     void testRemoveViaDescendingIterator() {
//         set.add("one");
//         set.add("two");
//         set.add("three");
//         set.add(null);
//         // Verify initial size
//         assertEquals(4, set.size());
//         Iterator<String> descIt = set.descendingIterator();
//         // Remove the first element returned by the descending iterator (null)
//         assertTrue(descIt.hasNext());
//         assertEquals(null, descIt.next());
//         descIt.remove();
//         // After removal, set should no longer contain null and size should be 3
//         assertEquals(3, set.size());
//         assertFalse(set.contains(null));
//         // Continue iteration to ensure iterator remains functional
//         List<String> remaining = new ArrayList<>();
//         while (descIt.hasNext()) {
//             remaining.add(descIt.next());
//         }
//         // Remaining elements should be in descending natural order without null
//         assertEquals(Arrays.asList("three", "two", "one"), remaining);
//     }

//     @Test
//     void testEmptySetNextThrows() {
//         Iterator<String> it = set.descendingIterator();
//         assertFalse(it.hasNext());
//         assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
//     }

//     @Test
//     void testSingleElement() {
//         set.add("A");
//         Iterator<String> it = set.descendingIterator();
//         assertTrue(it.hasNext());
//         assertEquals("A", it.next());
//         assertFalse(it.hasNext());
//         assertThrows(NoSuchElementException.class, it::next);
//     }

//     @Test
//     void testMultipleElements() {
//         set.addAll(Arrays.asList("a", "b", "c"));
//         Iterator<String> it = set.descendingIterator();
//         List<String> order = new ArrayList<>();
//         while (it.hasNext()) {
//             order.add(it.next());
//         }
//         assertEquals(Arrays.asList("c", "b", "a"), order);
//     }

//     @Test
//     void testNullElementOnly() {
//         set.add(null);
//         Iterator<String> it = set.descendingIterator();
//         assertTrue(it.hasNext());
//         assertNull(it.next());
//         assertFalse(it.hasNext());
//     }

//     @Test
//     void testRemoveOperation() {
//         set.addAll(Arrays.asList("A", "B", "C"));
//         Iterator<String> it = set.descendingIterator();
//         // iterator order: C, B, A
//         // skip C
//         assertEquals("C", it.next());
//         assertEquals("B", it.next());
//         // remove B
//         it.remove();
//         assertFalse(set.contains("B"));
//         assertEquals(2, set.size());
//         // Remaining elements should be C and A
//         List<String> remaining = new ArrayList<>(set);
//         // natural order for verification
//         Collections.sort(remaining);
//         assertEquals(Arrays.asList("A", "C"), remaining);
//     }

//     @Test
//     void testIllegalStateRemove() {
//         Iterator<String> it = set.descendingIterator();
//         assertThrows(IllegalStateException.class, it::remove, "remove() before next() must throw IllegalStateException");
//     }

//     @Test
//     void testRemoveAfterEnd() {
//         set.addAll(Arrays.asList("x", "y"));
//         Iterator<String> it = set.descendingIterator();
//         // Exhaust iterator
//         while (it.hasNext()) {
//             it.next();
//         }
//         assertFalse(it.hasNext());
//         assertThrows(IllegalStateException.class, it::remove, "remove() after iterator is exhausted must throw IllegalStateException");
//     }

//     @Test
//     void testRepeatedHasNextCalls() {
//         set.addAll(Arrays.asList("a", "b"));
//         Iterator<String> it = set.descendingIterator();
//         // Expected sequence: true, true (still before first next), false after exhaustion
//         List<Boolean> results = new ArrayList<>();
//         // true
//         results.add(it.hasNext());
//         // true (still true)
//         results.add(it.hasNext());
//         // consume "b"
//         it.next();
//         // true (still one element left)
//         results.add(it.hasNext());
//         // consume "a"
//         it.next();
//         // false
//         results.add(it.hasNext());
//         // false (stable)
//         results.add(it.hasNext());
//         // false (stable)
//         results.add(it.hasNext());
//         List<Boolean> expected = Arrays.asList(true, true, true, false, false, false, false);
//         assertEquals(expected, results);
//     }

    @Test
    void testNextAfterExhaustion() {
        set.add("only");
        Iterator<String> it = set.descendingIterator();
        assertEquals("only", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }

    @Test
    void testCustomComparatorReverseOrder() {
        // Reverse natural order comparator
        Comparator<Integer> reverse = Collections.reverseOrder();
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        intSet.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = intSet.descendingIterator();
        // Internal order is reverse (3,2,1); descending iterator should give natural order (1,2,3)
        List<Integer> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), order);
    }

    @Test
    void testMixedNullAndElements() {
        set.addAll(Arrays.asList("x", "y", null));
        Iterator<String> it = set.descendingIterator();
        List<String> order = new ArrayList<>();
        while (it.hasNext()) {
            order.add(it.next());
        }
        assertEquals(Arrays.asList("y", "x", null), order);
    }

    @Test
    void testConcurrentModification() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.descendingIterator();
        // Modify underlying set after iterator creation
        set.add("d");
        // Iterator should reflect snapshot (c,b,a) and not throw CME
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList("c", "b", "a"), iterated);
        // After iteration the set must contain the newly added element
        assertTrue(set.contains("d"));
        assertEquals(4, set.size());
    }

    @Test
    void testRemoveFirstElementViaIterator() {
        set.addAll(Arrays.asList("a", "b", "c"));
        // order: c, b, a
        Iterator<String> it = set.descendingIterator();
        assertEquals("c", it.next());
        // remove c
        it.remove();
        assertFalse(set.contains("c"));
        assertEquals(Arrays.asList("a", "b"), new ArrayList<>(set));
    }

    @Test
    void testRemoveLastElementViaIterator() {
        set.addAll(Arrays.asList("a", "b", "c"));
        // c, b, a
        Iterator<String> it = set.descendingIterator();
        // Advance to last element
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        // remove a
        it.remove();
        assertFalse(set.contains("a"));
        assertEquals(Arrays.asList("b", "c"), new ArrayList<>(set));
    }

    @Test
    void testNullInternalSetThrowsNPE() throws Exception {
        // Create instance via default constructor
        ConcurrentNavigableSetNullSafe<String> faulty = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set internalSet to null
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(faulty, null);
        assertThrows(NullPointerException.class, faulty::descendingIterator, "Calling descendingIterator() when internalSet is null must throw NPE");
    }

//     @Test
//     void testUnsupportedDescendingIteratorPropagation(@Mock NavigableSet<Object> mockSet) {
//         // Configure mock to throw UnsupportedOperationException on descendingIterator()
//         when(mockSet.descendingIterator()).thenThrow(new UnsupportedOperationException("not supported"));
//         // Wrap the mock via reflection
//         ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
//         try {
//             Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
//             f.setAccessible(true);
//             f.set(wrapper, mockSet);
//         } catch (Exception e) {
//             fail("Reflection setup failed: " + e);
//         }
//         assertThrows(UnsupportedOperationException.class, wrapper::descendingIterator, "UnsupportedOperationException from internalSet must propagate");
//     }

    @Test
    void testRemoveUnsupportedPropagation() throws Exception {
        // Create an unmodifiable navigable set (remove not supported)
        NavigableSet<String> base = new ConcurrentSkipListSet<>();
        base.add("immutable");
        NavigableSet<String> unmodifiable = Collections.unmodifiableNavigableSet(base);
        // Wrap via reflection
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        f.setAccessible(true);
        f.set(wrapper, unmodifiable);
        Iterator<String> it = wrapper.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals("immutable", it.next());
        // remove() should throw UnsupportedOperationException because underlying iterator is immutable
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() on an iterator backed by an unmodifiable set must throw UnsupportedOperationException");
    }

//     @SuppressWarnings("unchecked")
//     private E fromSentinel(Object o) {
//         return (o == NULL_MAX || o == NULL_MIN) ? null : (E) o;
//     }

//     @Override
//     public boolean add(E e) {
//         // NULL_MAX for add()
//         return internalSet.add(toSentinel(e, true));
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = false;
//         for (E e : c) {
//             // NULL_MIN for addAll()
//             changed |= internalSet.add(toSentinel(e, false));
//         }
//         return changed;
//     }

    @Override
    public boolean remove(Object o) {
        // a null argument matches either sentinel
        if (o == null) {
            boolean removed = internalSet.remove(NULL_MAX);
            removed |= internalSet.remove(NULL_MIN);
            return removed;
        }
        return internalSet.remove(o);
    }

    @Override
    public boolean contains(Object o) {
        if (o == null)
            return internalSet.contains(NULL_MAX) || internalSet.contains(NULL_MIN);
        return internalSet.contains(o);
    }

    @Override
    public int size() {
        return internalSet.size();
    }

    @Override
    public void clear() {
        internalSet.clear();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return new NullSafeIterator(internalSet.iterator());
//     }

//     @Override
//     public Iterator<E> descendingIterator() {
//         return new NullSafeIterator(internalSet.descendingIterator());
//     }

//     @Override
//     public E lower(E e) {
//         Object s = toSentinel(e, true);
//         return fromSentinel(internalSet.lower(s));
//     }

//     @Override
//     public E floor(E e) {
//         Object s = toSentinel(e, true);
//         return fromSentinel(internalSet.floor(s));
//     }

//     @Override
//     public E ceiling(E e) {
//         Object s = toSentinel(e, true);
//         return fromSentinel(internalSet.ceiling(s));
//     }

//     @Override
//     public E higher(E e) {
//         Object s = toSentinel(e, true);
//         return fromSentinel(internalSet.higher(s));
//     }

//     @Override
//     public E pollFirst() {
//         return fromSentinel(internalSet.pollFirst());
//     }

//     @Override
//     public E pollLast() {
//         return fromSentinel(internalSet.pollLast());
//     }

//     @Override
//     public NavigableSet<E> descendingSet() {
//         return new ConcurrentNavigableSetNullSafe<>(userComparator) {
// 
//             {
//                 // copy the internal representation (snapshot) – this set is immutable for the caller
//                 this.internalSet.clear();
//                 this.internalSet.addAll(ConcurrentNavigableSetNullSafe.this.internalSet.descendingSet());
//             }
//         };
//     }

//     @Override
//     public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
//         Object from = toSentinel(fromElement, true);
//         Object to = toSentinel(toElement, true);
//         NavigableSet<Object> sub = internalSet.subSet(from, fromInclusive, to, toInclusive);
//         ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(userComparator);
//         result.internalSet.addAll(sub);
//         return result;
//     }

//     @Override
//     public NavigableSet<E> headSet(E toElement, boolean inclusive) {
//         Object to = toSentinel(toElement, true);
//         NavigableSet<Object> head = internalSet.headSet(to, inclusive);
//         ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(userComparator);
//         result.internalSet.addAll(head);
//         return result;
//     }

//     @Override
//     public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
//         Object from = toSentinel(fromElement, true);
//         NavigableSet<Object> tail = internalSet.tailSet(from, inclusive);
//         ConcurrentNavigableSetNullSafe<E> result = new ConcurrentNavigableSetNullSafe<>(userComparator);
//         result.internalSet.addAll(tail);
//         return result;
//     }

//     @Override
//     public Comparator<? super E> comparator() {
//         return userComparator;
//     }

//     @Override
//     public SortedSet<E> subSet(E fromElement, E toElement) {
//         return subSet(fromElement, true, toElement, false);
//     }

//     @Override
//     public SortedSet<E> headSet(E toElement) {
//         return headSet(toElement, false);
//     }

//     @Override
//     public SortedSet<E> tailSet(E fromElement) {
//         return tailSet(fromElement, true);
//     }

//     @Override
//     public E first() {
//         return fromSentinel(internalSet.first());
//     }

//     @Override
//     public E last() {
//         return fromSentinel(internalSet.last());
//     }

    @Override
    public Object[] toArray() {
        Object[] arr = internalSet.toArray();
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == NULL_MAX || arr[i] == NULL_MIN)
                arr[i] = null;
        }
        return arr;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        Object[] raw = internalSet.toArray();
        int size = raw.length;
        if (a.length < size)
            a = (T[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), size);
        for (int i = 0; i < size; i++) {
            a[i] = (T) (raw[i] == NULL_MAX || raw[i] == NULL_MIN ? null : raw[i]);
        }
        if (a.length > size)
            a[size] = null;
        return a;
    }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         for (Object o : c) if (!contains(o))
//             return false;
//         return true;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean changed = false;
//         Iterator<Object> it = internalSet.iterator();
//         while (it.hasNext()) {
//             Object cur = it.next();
//             Object value = (cur == NULL_MAX || cur == NULL_MIN) ? null : cur;
//             if (!c.contains(value)) {
//                 it.remove();
//                 changed = true;
//             }
//         }
//         return changed;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean changed = false;
//         for (Object o : c) {
//             changed |= remove(o);
//         }
//         return changed;
//     }

//     @Override
//     public Spliterator<E> spliterator() {
//         return Spliterators.spliterator(this, Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.ORDERED);
//     }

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
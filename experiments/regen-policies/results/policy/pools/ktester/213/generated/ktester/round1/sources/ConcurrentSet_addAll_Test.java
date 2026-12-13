package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Objects;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_addAll_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> intSet;

    /**
     * A set of Strings used for null‑handling tests.
     */
    private ConcurrentSet<String> stringSet;

    /**
     * Sentinel used to represent a {@code null} entry inside the map.
     */
    private static final Object NULL_ITEM = new Object();

    /**
     * The backing map – the value is a dummy Boolean.
     */
    private final ConcurrentHashMap<Object, Boolean> map = new ConcurrentHashMap<>();

    /**
     * A simple collection that throws {@link ConcurrentModificationException}
     * after the first element is retrieved. Used to verify that addAll does
     * not swallow such exceptions.
     */
    private static class ModifyingDuringIterationCollection<E> implements Collection<E> {

        private final List<E> backing;

        ModifyingDuringIterationCollection(List<E> data) {
            this.backing = new ArrayList<>(data);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = backing.iterator();

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    if (!first && it.hasNext()) {
                        // Simulate concurrent modification after the first element.
                        throw new ConcurrentModificationException("Simulated CME");
                    }
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (!first) {
                        // This path is not expected to be reached because hasNext() already throws.
                        throw new ConcurrentModificationException("Simulated CME");
                    }
                    first = false;
                    return it.next();
                }
            };
        }

        /* The remaining Collection methods delegate to the backing list.
         * They are not relevant for the test but must be present to satisfy the interface. */
        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public Object[] toArray() {
            return backing.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return backing.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return backing.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return backing.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return backing.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return backing.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return backing.retainAll(c);
        }

        @Override
        public void clear() {
            backing.clear();
        }
    }

    /**
     * A thread‑safe {@link Set} implementation based on {@link ConcurrentHashMap}.
     * Supports {@code null} elements via a sentinel object.
     *
     * @param <T> the type of elements maintained by this set
     */
    class ConcurrentSet<T> implements Set<T> {

        /**
         * Sentinel used to represent a {@code null} entry inside the map.
         */
        private static final Object NULL_ITEM = new Object();

        /**
         * The backing map – the value is a dummy Boolean.
         */
        private final ConcurrentHashMap<Object, Boolean> map = new ConcurrentHashMap<>();

        @Override
        public boolean add(T e) {
            Object key = (e == null) ? NULL_ITEM : e;
            return map.putIfAbsent(key, Boolean.TRUE) == null;
        }

        /**
         * Final to avoid Mockito spying on this method (Mockito does not intercept final methods).
         */
        @Override
        public final boolean addAll(Collection<? extends T> c) {
            Objects.requireNonNull(c, "The collection to add must not be null");
            boolean modified = false;
            for (Object o : c) {
                // Allow null elements – they will be stored using the sentinel.
                @SuppressWarnings("unchecked")
                T // This cast will trigger ClassCastException for incompatible types.
                e = (T) o;
                if (add(e)) {
                    modified = true;
                }
            }
            return modified;
        }

        @Override
        public void clear() {
            map.clear();
        }

        @Override
        public boolean contains(Object o) {
            Object key = (o == null) ? NULL_ITEM : o;
            return map.containsKey(key);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            for (Object o : c) {
                if (!contains(o)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean isEmpty() {
            return map.isEmpty();
        }

        @Override
        public Iterator<T> iterator() {
            final Iterator<Object> it = map.keySet().iterator();
            return new Iterator<T>() {

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @SuppressWarnings("unchecked")
                @Override
                public T next() {
                    Object key = it.next();
                    return (key == NULL_ITEM) ? null : (T) key;
                }

                @Override
                public void remove() {
                    it.remove();
                }
            };
        }

        @Override
        public int size() {
            return map.size();
        }

        @Override
        public Object[] toArray() {
            Object[] raw = map.keySet().toArray();
            for (int i = 0; i < raw.length; i++) {
                if (raw[i] == NULL_ITEM)
                    raw[i] = null;
            }
            return raw;
        }

        @Override
        @SuppressWarnings("unchecked")
        public <U> U[] toArray(U[] a) {
            Object[] raw = toArray();
            if (a.length < raw.length) {
                a = (U[]) java.lang.reflect.Array.newInstance(a.getClass().getComponentType(), raw.length);
            }
            System.arraycopy(raw, 0, a, 0, raw.length);
            if (a.length > raw.length)
                a[raw.length] = null;
            return a;
        }

        @Override
        public boolean remove(Object o) {
            Object key = (o == null) ? NULL_ITEM : o;
            return map.remove(key) != null;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            boolean modified = false;
            for (Object o : c) {
                if (remove(o))
                    modified = true;
            }
            return modified;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            boolean modified = false;
            for (Iterator<Object> it = map.keySet().iterator(); it.hasNext(); ) {
                Object key = it.next();
                Object actual = (key == NULL_ITEM) ? null : key;
                if (!c.contains(actual)) {
                    it.remove();
                    modified = true;
                }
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
            return this.containsAll(that) && that.containsAll(this);
        }

        @Override
        public int hashCode() {
            int h = 0;
            for (T e : this) h += (e == null) ? 0 : e.hashCode();
            return h;
        }

        @Override
        public String toString() {
            return this.stream().map(e -> e == null ? "null" : e.toString()).collect(java.util.stream.Collectors.joining(", ", "[", "]"));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        intSet = new ConcurrentSet<>();
        stringSet = new ConcurrentSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        intSet.clear();
        stringSet.clear();
    }

    @Test
    void testAddAllReturnsTrueWhenElementsAreAdded() {
        List<Integer> toAdd = List.of(1, 2, 3);
        boolean modified = intSet.addAll(toAdd);
        assertTrue(modified, "addAll should return true when new elements are added");
        assertEquals(3, intSet.size(), "Set should contain three elements after addAll");
        assertTrue(intSet.containsAll(toAdd), "All added elements must be present");
    }

    @Test
    void testAddAllReturnsFalseWhenNoNewElements() {
        intSet.addAll(List.of(1, 2, 3));
        boolean modified = intSet.addAll(List.of(1, 2, 3));
        assertFalse(modified, "addAll should return false when collection adds no new elements");
        assertEquals(3, intSet.size(), "Set size must stay unchanged");
    }

    @Test
    void testAddAllWithEmptyCollection() {
        boolean modified = intSet.addAll(Collections.emptyList());
        assertFalse(modified, "addAll on an empty collection should return false");
        assertTrue(intSet.isEmpty(), "Set must remain empty");
    }

    @Test
    void testAddAllHandlesNullElements() {
        // Use a mutable list that permits nulls.
        List<String> withNull = new ArrayList<>(java.util.Arrays.asList("a", null, "b"));
        boolean modified = stringSet.addAll(withNull);
        assertTrue(modified, "addAll should report modification when null is added");
        assertEquals(3, stringSet.size(), "Set should contain three elements including null");
        assertTrue(stringSet.contains(null), "Set must contain the null sentinel");
        assertTrue(stringSet.containsAll(List.of("a", "b")), "Set must contain non‑null elements");
    }

    @Test
    void testAddAllDoesNotAddDuplicatesWithinTheSuppliedCollection() {
        List<Integer> dupes = List.of(1, 2, 2, 3, 1);
        boolean modified = intSet.addAll(dupes);
        assertTrue(modified, "addAll should return true when at least one new element is added");
        assertEquals(3, intSet.size(), "Set should contain only distinct elements");
        assertTrue(intSet.containsAll(List.of(1, 2, 3)), "All distinct elements must be present");
    }

    @Test
    void testAddAllDelegatesToAddForEachElement() {
        ConcurrentSet<Integer> spySet = spy(new ConcurrentSet<>());
        List<Integer> source = List.of(10, 20, 30);
        spySet.addAll(source);
        for (Integer i : source) {
            verify(spySet, times(1)).add(i);
        }
        verifyNoMoreInteractions(spySet);
    }

    @Test
    void testConcurrentAddAllDoesNotThrowAndProducesCorrectSize() throws InterruptedException {
        final int threadCount = 4;
        final int perThread = 500;
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < threadCount; t++) {
            Thread th = new Thread(() -> {
                List<Integer> batch = new ArrayList<>(perThread);
                for (int i = 0; i < perThread; i++) {
                    batch.add(i);
                }
                intSet.addAll(batch);
            });
            threads.add(th);
            th.start();
        }
        for (Thread th : threads) {
            th.join();
        }
        assertEquals(perThread, intSet.size(), "After concurrent addAll calls the set size should equal the distinct element count");
        for (int i = 0; i < perThread; i++) {
            assertTrue(intSet.contains(i), "Set must contain element " + i);
        }
    }

    /**
     * addAll with all new elements (["A","B","C"]).
     */
    @Test
    void testAddAllAllNewElements() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> col = List.of("A", "B", "C");
        boolean modified = set.addAll(col);
        assertTrue(modified, "addAll should return true when all elements are new");
        assertEquals(3, set.size(), "Set size should match number of distinct added elements");
        assertTrue(set.containsAll(col), "All supplied elements must be present");
    }

    /**
     * addAll with some existing elements (pre‑populate with "W", then add ["X","Y","Z","W"]).
     */
    @Test
    void testAddAllSomeExistingElements() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("W");
        List<String> col = List.of("X", "Y", "Z", "W");
        boolean modified = set.addAll(col);
        assertTrue(modified, "addAll should return true because new elements were added");
        assertEquals(4, set.size(), "Set should contain the original plus newly added distinct elements");
        assertTrue(set.containsAll(List.of("W", "X", "Y", "Z")), "All distinct elements must be present");
    }

    /**
     * addAll with all existing elements (pre‑populate with "M","N", then add ["M","N"]).
     */
    @Test
    void testAddAllAllExistingElements() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.addAll(List.of("M", "N"));
        List<String> col = List.of("M", "N");
        boolean modified = set.addAll(col);
        assertFalse(modified, "addAll should return false when no new elements are added");
        assertEquals(2, set.size(), "Set size must remain unchanged");
        assertTrue(set.containsAll(col), "Set must still contain the original elements");
    }

    /**
     * addAll with null collection – expect NullPointerException.
     */
    @Test
    void testAddAllNullCollection() {
        assertThrows(NullPointerException.class, () -> intSet.addAll(null), "Passing null as the collection should throw NullPointerException");
    }

    /**
     * addAll with duplicate elements in collection (["A","A","B"]).
     */
    @Test
    void testAddAllDuplicateElementsInCollection() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        List<String> col = List.of("A", "A", "B");
        boolean modified = set.addAll(col);
        assertTrue(modified, "addAll should return true because at least one new element is added");
        assertEquals(2, set.size(), "Set should contain only distinct elements");
        assertTrue(set.containsAll(List.of("A", "B")), "Set must contain the distinct elements");
    }

    /**
     * addAll with a null element inside the collection – expect NullPointerException.
     */
    @Test
    void testAddAllNullElementInCollection() {
        // Build a collection that contains a null without triggering List.of's NPE.
        List<String> col = new ArrayList<>(java.util.Arrays.asList("first", null, "last"));
        assertThrows(NullPointerException.class, () -> stringSet.addAll(col), "Adding a collection that contains a null element should propagate NullPointerException");
    }

    /**
     * addAll with incompatible element type (raw Collection<Integer> into ConcurrentSet<String>).
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    void testAddAllIncompatibleElementType() {
        ConcurrentSet<String> set = new ConcurrentSet<>();
        Collection raw = List.of(1, 2, 3);
        assertThrows(ClassCastException.class, () -> set.addAll(raw), "Adding elements of the wrong type should result in ClassCastException");
    }

    /**
     * addAll with a collection whose iterator throws ConcurrentModificationException.
     */
    @Test
    void testAddAllCollectionThrowsConcurrentModificationException() {
        Collection<Integer> badCollection = new ModifyingDuringIterationCollection<>(List.of(1, 2, 3));
        assertThrows(ConcurrentModificationException.class, () -> intSet.addAll(badCollection), "Iterator throwing CME should propagate out of addAll");
    }
}

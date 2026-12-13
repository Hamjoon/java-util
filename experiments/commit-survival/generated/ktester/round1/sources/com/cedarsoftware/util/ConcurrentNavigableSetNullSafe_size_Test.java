package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentNavigableMap;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_size_Test {

    /**
     * Set instance used by the tests.
     */
    private NavigableSet<String> set;

    /**
     * Comparator that orders strings by length (null is treated as length 0).
     */
    private static final Comparator<String> LENGTH_COMPARATOR = Comparator.comparingInt(s -> s == null ? 0 : s.length());

    /**
     * A minimal NavigableSet implementation whose {@code size()} method
     * always throws {@link IllegalStateException}. All other operations are
     * unsupported because they are not needed for the size() tests.
     */
    private static class ThrowingNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        @Override
        public int size() {
            throw new IllegalStateException("Simulated broken internal state");
        }

        // The remaining methods are either no‑ops or throw UnsupportedOperationException.
        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public E lower(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E floor(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E ceiling(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E higher(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E pollFirst() {
            throw new UnsupportedOperationException();
        }

        @Override
        public E pollLast() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<E> descendingIterator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Comparator<? super E> comparator() {
            return null;
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E first() {
            throw new UnsupportedOperationException();
        }

        @Override
        public E last() {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * A minimal NavigableSet implementation whose {@code size()} method
     * always throws {@link UnsupportedOperationException}.
     */
    private static class UnsupportedOperationNavigableSet<E> extends AbstractSet<E> implements NavigableSet<E> {

        @Override
        public int size() {
            throw new UnsupportedOperationException("size() not supported");
        }

        // The remaining methods are either no‑ops or throw UnsupportedOperationException.
        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public E lower(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E floor(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E ceiling(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E higher(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E pollFirst() {
            throw new UnsupportedOperationException();
        }

        @Override
        public E pollLast() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> descendingSet() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<E> descendingIterator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> subSet(E fromElement, boolean fromInclusive, E toElement, boolean toInclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> headSet(E toElement, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public NavigableSet<E> tailSet(E fromElement, boolean inclusive) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Comparator<? super E> comparator() {
            return null;
        }

        @Override
        public SortedSet<E> subSet(E fromElement, E toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<E> headSet(E toElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SortedSet<E> tailSet(E fromElement) {
            throw new UnsupportedOperationException();
        }

        @Override
        public E first() {
            throw new UnsupportedOperationException();
        }

        @Override
        public E last() {
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we start with the no‑arg constructor.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test contamination.
        if (set != null) {
            set.clear();
        }
    }

    @Test
    void sizeOnNewSetIsZero() {
        assertEquals(0, set.size(), "A newly created set should have size 0");
    }

    @Test
    void sizeAfterAddingElements() {
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        assertEquals(4, set.size(), "Size should reflect the number of distinct elements added");
    }

    @Test
    void sizeIgnoresDuplicateAdds() {
        assertTrue(set.add("apple"));
        assertFalse(set.add("apple"), "Adding a duplicate should return false");
        assertTrue(set.add(null));
        assertFalse(set.add(null), "Adding a duplicate null should return false");
        assertEquals(2, set.size(), "Size must not increase when duplicates are added");
    }

    @Test
    void sizeAfterRemoval() {
        set.addAll(Arrays.asList("apple", "banana", "cherry", null));
        assertEquals(4, set.size());
        assertTrue(set.remove("banana"));
        assertFalse(set.remove("banana"), "Removing an absent element should return false");
        assertTrue(set.remove(null));
        assertEquals(2, set.size(), "Size should decrease after successful removals");
    }

    @Test
    void sizeAfterClear() {
        set.addAll(Arrays.asList("apple", "banana", null));
        assertEquals(3, set.size());
        set.clear();
        assertEquals(0, set.size(), "Size must be zero after clear()");
        assertTrue(set.isEmpty(), "Set should report empty after clear()");
    }

    @Test
    void sizeWithComparatorConstructor() {
        // Use the length‑based comparator.
        set = new ConcurrentNavigableSetNullSafe<>(LENGTH_COMPARATOR);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        assertEquals(4, set.size(), "Size should be correct regardless of custom comparator");
    }

    @Test
    void sizeWithCollectionConstructor() {
        Collection<String> initial = Arrays.asList("apple", "banana", null, "cherry");
        set = new ConcurrentNavigableSetNullSafe<>(initial);
        assertEquals(4, set.size(), "Constructor that takes a collection must reflect its size");
    }

    @Test
    void sizeRemainsConsistentUnderConcurrentModification() throws InterruptedException {
        // Populate with a known number of elements.
        for (int i = 0; i < 1000; i++) {
            set.add("val-" + i);
        }
        assertEquals(1000, set.size());
        // Start a thread that adds another 1000 distinct elements.
        Thread adder = new Thread(() -> {
            for (int i = 1000; i < 2000; i++) {
                set.add("val-" + i);
            }
        });
        adder.start();
        // Wait for completion.
        adder.join();
        assertEquals(2000, set.size(), "Size must reflect all elements added concurrently");
    }

    /**
     * Uses reflection to replace the private {@code internalSet} field of the wrapper.
     *
     * @param wrapper the instance whose internal set should be replaced
     * @param newSet  the NavigableSet to inject (may be null to simulate a broken wrapper)
     */
    @SuppressWarnings("unchecked")
    private static void setInternalSet(ConcurrentNavigableSetNullSafe<?> wrapper, NavigableSet<?> newSet) {
        try {
            Field f = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
            f.setAccessible(true);
            f.set(wrapper, newSet);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void sizeWhenUnderlyingSetIsEmpty() {
        // Replace internalSet with an empty ConcurrentSkipListSet.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, new ConcurrentSkipListSet<>());
        assertEquals(0, wrapper.size(), "When the underlying NavigableSet is empty, size() should return 0.");
    }

    @Test
    void sizeWhenUnderlyingSetHasThreeElements() {
        // Underlying set with three distinct elements.
        NavigableSet<Object> underlying = new TreeSet<>(Set.of("a", "b", "c"));
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, underlying);
        assertEquals(3, wrapper.size(), "When the underlying NavigableSet contains three distinct elements, size() should return 3.");
    }

    @Test
    void sizeAfterAddingSingleElement() {
        // Use default wrapper (empty internal set) and add one element.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        wrapper.add("single");
        assertEquals(1, wrapper.size(), "After adding a single element via add(E), size() should reflect the new size (1).");
    }

    @Test
    void sizeIgnoresDuplicateAddSequence() {
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(wrapper.add("x"));
        assertFalse(wrapper.add("x"));
        assertEquals(1, wrapper.size(), "Adding a duplicate element should not increase the size; after adding \"x\" twice, size() remains 1.");
    }

    @Test
    void sizeWithLargeNumberOfDistinctElements() {
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 0; i < 1000; i++) {
            wrapper.add("elem" + i);
        }
        assertEquals(1000, wrapper.size(), "Insert 1,000 distinct elements; size() must report 1000, testing scalability.");
    }

    @Test
    void sizeAfterClearOperationOnNonEmptySet() {
        NavigableSet<Object> underlying = new TreeSet<>(Set.of("a", "b", "c"));
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, underlying);
        wrapper.clear();
        assertEquals(0, wrapper.size(), "Calling clear() on a non‑empty underlying set should reset its size to 0.");
    }

    @Test
    void sizeAfterRemovingExistingElement() {
        NavigableSet<Object> underlying = new TreeSet<>(Set.of("alpha", "beta", "gamma"));
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, underlying);
        assertTrue(wrapper.remove("beta"));
        assertEquals(2, wrapper.size(), "Removing an existing element reduces the size; after removing \"beta\" size() returns 2.");
    }

    @Test
    void sizeAfterPollFirstRemovesOneElement() {
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        wrapper.addAll(Arrays.asList("first", "second", "third"));
        assertEquals("first", wrapper.pollFirst());
        assertEquals(2, wrapper.size(), "pollFirst() removes the lowest element; after polling the first, size() should be 2.");
    }

    @Test
    void sizeWithCustomComparatorReverseOrder() {
        NavigableSet<Object> underlying = new ConcurrentSkipListSet<>(Collections.reverseOrder());
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, underlying);
        wrapper.add("a");
        wrapper.add("b");
        wrapper.add("c");
        assertEquals(3, wrapper.size(), "A ConcurrentSkipListSet created with a custom comparator (reverse order) still reports the correct element count.");
    }

    @Test
    void addNullToUnderlyingSkipListSetThrowsNPE() {
        // The wrapper delegates to a plain ConcurrentSkipListSet which does not allow null.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, new ConcurrentSkipListSet<>());
        assertThrows(NullPointerException.class, () -> wrapper.add(null), "Adding null to a ConcurrentSkipListSet should propagate NullPointerException.");
        // Size must remain unchanged (still 0).
        assertEquals(0, wrapper.size(), "Size remains unchanged after failed null insertion.");
    }

    @Test
    void sizeWhenInternalSetIsNullThrowsNPE() {
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        // Force internalSet to null via reflection.
        setInternalSet(wrapper, null);
        assertThrows(NullPointerException.class, wrapper::size, "When the wrapper's internalSet field is null, invoking size() should throw NullPointerException.");
    }

    @Test
    void sizePropagatesIllegalStateExceptionFromUnderlyingSet() {
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, new ThrowingNavigableSet<>());
        assertThrows(IllegalStateException.class, wrapper::size, "If the underlying NavigableSet implementation throws IllegalStateException, size() must propagate it.");
    }

    @Test
    void sizePropagatesUnsupportedOperationExceptionFromUnderlyingSet() {
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>();
        setInternalSet(wrapper, new UnsupportedOperationNavigableSet<>());
        assertThrows(UnsupportedOperationException.class, wrapper::size, "When the underlying NavigableSet does not support size(), the wrapper should let the exception bubble up.");
    }
}
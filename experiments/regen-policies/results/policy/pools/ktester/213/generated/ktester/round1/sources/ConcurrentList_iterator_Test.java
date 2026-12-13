package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@ExtendWith(MockitoExtension.class)
class ConcurrentList_iterator_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentList<Integer> concurrentList;

    @BeforeEach
    void setupBeforeEach() {
        // Use the no‑arg constructor (stand‑alone mode) for simplicity.
        concurrentList = new ConcurrentList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to avoid accidental cross‑test contamination.
        concurrentList.clear();
    }

    /**
     * Verify that {@code iterator()} returns an iterator over a *snapshot* of the list.
     * Elements added after the iterator is obtained must not appear during iteration.
     */
    @Test
    void iteratorProvidesSnapshot() {
        // Populate the list with an initial set of elements.
        concurrentList.addAll(List.of(1, 2, 3));
        // Obtain the iterator – this should capture a snapshot of the current state.
        Iterator<Integer> snapshotIter = concurrentList.iterator();
        // Modify the underlying list after the iterator has been created.
        concurrentList.add(4);
        concurrentList.remove(Integer.valueOf(2));
        // The snapshot iterator must still see only the original three elements.
        List<Integer> iterated = new ArrayList<>();
        snapshotIter.forEachRemaining(iterated::add);
        assertEquals(List.of(1, 2, 3), iterated, "Iterator should reflect the list state at the moment of creation, not subsequent modifications");
    }

    /**
     * Verify that an iterator over an empty {@code ConcurrentList} behaves correctly.
     */
    @Test
    void iteratorOnEmptyList() {
        assertTrue(concurrentList.isEmpty(), "List should be empty before obtaining iterator");
        Iterator<Integer> it = concurrentList.iterator();
        assertNotNull(it, "Iterator should never be null");
        assertFalse(it.hasNext(), "Iterator over an empty list must report no next element");
    }

    /**
     * The iterator returned is a standard {@link java.util.Iterator} from a copied {@link ArrayList}.
     * Calling {@code remove()} on this iterator must affect only the snapshot, leaving the original list unchanged.
     */
    @Test
    void iteratorRemoveDoesNotAffectUnderlyingList() {
        concurrentList.addAll(List.of(10, 20, 30));
        Iterator<Integer> it = concurrentList.iterator();
        assertTrue(it.hasNext(), "Iterator should have elements");
        // Remove the first element via the iterator.
        // advance to first element (10)
        it.next();
        // removes 10 from the *snapshot* ArrayList
        it.remove();
        // The underlying ConcurrentList must still contain all original elements.
        assertEquals(List.of(10, 20, 30), concurrentList, "Removing via the iterator must not modify the underlying ConcurrentList");
    }

    /**
     * When the list is wrapped around an existing mutable list, the iterator still returns a snapshot.
     */
    @Test
    void iteratorWorksWithWrapperMode() {
        List<Integer> backing = new ArrayList<>(List.of(5, 6, 7));
        ConcurrentList<Integer> wrapped = new ConcurrentList<>(backing);
        Iterator<Integer> it = wrapped.iterator();
        // Change the backing list after the iterator is obtained.
        backing.add(8);
        backing.remove(Integer.valueOf(6));
        // The iterator must still reflect the original snapshot (5,6,7).
        List<Integer> collected = new ArrayList<>();
        it.forEachRemaining(collected::add);
        assertEquals(List.of(5, 6, 7), collected, "Iterator from a wrapped list must also be a snapshot of the list at creation time");
    }

    /**
     * Non‑empty list iterator – verifies order and hasNext() semantics.
     */
    @Test
    void nonEmptyIteratorReturnsElementsInInsertionOrder() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("alpha", "beta", "gamma"));
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext(), "hasNext() should be true before first element");
        assertEquals("alpha", it.next(), "First element should be 'alpha'");
        assertTrue(it.hasNext(), "hasNext() should be true before second element");
        assertEquals("beta", it.next(), "Second element should be 'beta'");
        assertTrue(it.hasNext(), "hasNext() should be true before third element");
        assertEquals("gamma", it.next(), "Third element should be 'gamma'");
        assertFalse(it.hasNext(), "hasNext() must be false after the last element");
    }

    /**
     * Non‑empty iterator – calling next() after exhaustion must throw NoSuchElementException.
     */
    @Test
    void iteratorNextThrowsAfterExhaustion() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("alpha", "beta", "gamma"));
        Iterator<String> it = list.iterator();
        // Exhaust the iterator
        while (it.hasNext()) {
            it.next();
        }
        assertThrows(NoSuchElementException.class, it::next, "Calling next() when hasNext() is false must throw NoSuchElementException");
    }

    /**
     * Snapshot isolation – iterator must remain valid after the underlying list is cleared.
     */
    @Test
    void iteratorRemainsValidAfterClear() {
        concurrentList.addAll(List.of(1, 2, 3));
        Iterator<Integer> snapshot = concurrentList.iterator();
        // Clear the underlying list after obtaining the iterator.
        concurrentList.clear();
        assertTrue(concurrentList.isEmpty(), "Underlying list should be empty after clear()");
        // Snapshot iterator must still produce the original elements.
        List<Integer> collected = new ArrayList<>();
        snapshot.forEachRemaining(collected::add);
        assertEquals(List.of(1, 2, 3), collected, "Iterator should still return the original elements after the list is cleared");
    }

    /**
     * Iterator.remove() called before any next() must throw IllegalStateException.
     */
    @Test
    void iteratorRemoveBeforeNextThrows() {
        concurrentList.addAll(List.of(1, 2, 3));
        Iterator<Integer> it = concurrentList.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    /**
     * Multiple consecutive remove() calls without an intervening next() must throw IllegalStateException.
     */
    @Test
    void iteratorMultipleRemovesWithoutNextThrows() {
        concurrentList.addAll(List.of(1, 2, 3));
        Iterator<Integer> it = concurrentList.iterator();
        // advance to first element
        it.next();
        // first removal – allowed
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without next() must throw IllegalStateException");
    }

    /**
     * Iterator correctly returns {@code null} values present in the list.
     */
    @Test
    void iteratorHandlesNullElements() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(null, "foo", null));
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext(), "First element (null) should be present");
        assertNull(it.next(), "First element should be null");
        assertTrue(it.hasNext(), "Second element ('foo') should be present");
        assertEquals("foo", it.next(), "Second element should be 'foo'");
        assertTrue(it.hasNext(), "Third element (null) should be present");
        assertNull(it.next(), "Third element should be null");
        assertFalse(it.hasNext(), "Iterator must report no more elements after third");
    }

    /**
     * Two iterators created at different times see different snapshots of the list.
     */
    @Test
    void iteratorsCreatedAtDifferentTimesSeeDifferentSnapshots() {
        concurrentList.addAll(List.of(10, 20));
        // snapshot [10,20]
        Iterator<Integer> iterator1 = concurrentList.iterator();
        // Modify the underlying list.
        concurrentList.add(30);
        // snapshot [10,20,30]
        Iterator<Integer> iterator2 = concurrentList.iterator();
        // iterator1 should only see the original two elements.
        List<Integer> first = new ArrayList<>();
        iterator1.forEachRemaining(first::add);
        assertEquals(List.of(10, 20), first, "First iterator should reflect state before modification");
        // iterator2 should see all three elements.
        List<Integer> second = new ArrayList<>();
        iterator2.forEachRemaining(second::add);
        assertEquals(List.of(10, 20, 30), second, "Second iterator should reflect state after modification");
    }

    /**
     * Two iterators obtained consecutively without intervening modifications share the same snapshot
     * and operate independently.
     */
    @Test
    void iteratorsCreatedSimultaneouslyAreIndependentButEqualSnapshots() {
        ConcurrentList<String> list = new ConcurrentList<>();
        list.addAll(List.of("p", "q"));
        Iterator<String> iteratorA = list.iterator();
        Iterator<String> iteratorB = list.iterator();
        // Consume one element from iteratorA.
        assertEquals("p", iteratorA.next(), "iteratorA first element should be 'p'");
        // iteratorB must still see the full sequence.
        assertTrue(iteratorB.hasNext(), "iteratorB should still have elements");
        assertEquals("p", iteratorB.next(), "iteratorB first element should also be 'p'");
        assertEquals("q", iteratorB.next(), "iteratorB second element should be 'q'");
        assertFalse(iteratorB.hasNext(), "iteratorB must be exhausted after two elements");
    }

    /**
     * Invoking {@code iterator()} when the internal backing list is {@code null}
     * should result in a {@link NullPointerException}.
     *
     * This test uses reflection to corrupt the private {@code list} field.
     */
    @Test
    void iteratorThrowsWhenUnderlyingListIsNull() throws Exception {
        // Populate the list so that the constructor has created a backing list.
        concurrentList.add(1);
        // Use reflection to set the private field 'list' to null.
        Field listField = ConcurrentList.class.getDeclaredField("list");
        listField.setAccessible(true);
        listField.set(concurrentList, null);
        // Expect NPE when iterator() attempts to copy the null list.
        assertThrows(NullPointerException.class, concurrentList::iterator, "Calling iterator() with a null internal list should throw NullPointerException");
    }
}

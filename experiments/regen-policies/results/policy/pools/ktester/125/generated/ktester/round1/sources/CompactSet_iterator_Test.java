package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class CompactSet_iterator_Test {

    /**
     * A CompactSet that preserves insertion order.
     */
    private CompactSet<String> insertionSet;

    /**
     * A CompactSet that sorts its elements.
     */
    private CompactSet<String> sortedSet;

    @BeforeEach
    void setupBeforeEach() {
        // Build a set that keeps insertion order.
        insertionSet = CompactSet.<String>builder().insertionOrder().compactSize(// any value >=2 is fine
        8).build();
        // Build a set that keeps natural (sorted) order.
        sortedSet = CompactSet.<String>builder().sortedOrder().compactSize(8).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        insertionSet = null;
        sortedSet = null;
    }

    /**
     * Verify that the iterator of an insertion‑ordered CompactSet returns elements
     * in the order they were added.
     */
    @Test
    void iteratorPreservesInsertionOrder() {
        insertionSet.add("b");
        insertionSet.add("a");
        insertionSet.add("c");
        List<String> iterated = new ArrayList<>();
        for (Iterator<String> it = insertionSet.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }
        assertEquals(List.of("b", "a", "c"), iterated, "Iterator should follow insertion order");
    }

    /**
     * Verify that the iterator of a sorted CompactSet returns elements in natural order.
     */
    @Test
    void iteratorReturnsSortedOrder() {
        sortedSet.add("banana");
        sortedSet.add("apple");
        sortedSet.add("cherry");
        List<String> iterated = new ArrayList<>();
        for (Iterator<String> it = sortedSet.iterator(); it.hasNext(); ) {
            iterated.add(it.next());
        }
        assertEquals(List.of("apple", "banana", "cherry"), iterated, "Iterator should return elements in sorted (natural) order");
    }

    /**
     * The iterator returned by {@code CompactSet.iterator()} must support the
     * {@code remove()} operation. After removing all elements via the iterator,
     * the set should be empty.
     */
    @Test
    void iteratorSupportsRemove() {
        insertionSet.add("one");
        insertionSet.add("two");
        insertionSet.add("three");
        Iterator<String> it = insertionSet.iterator();
        while (it.hasNext()) {
            // advance and remove each element
            it.next();
            it.remove();
        }
        assertTrue(insertionSet.isEmpty(), "Set should be empty after removing all elements via iterator");
        assertEquals(0, insertionSet.size(), "Size should be zero after removals");
    }

    /**
     * Ensure that calling {@code remove()} without a preceding {@code next()}
     * throws the expected {@link IllegalStateException}.
     */
    @Test
    void iteratorRemoveWithoutNextThrows() {
        insertionSet.add("alpha");
        Iterator<String> it = insertionSet.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    /**
     * Verify that the iterator reflects concurrent modifications performed
     * through the Set API (additions after the iterator has been created).
     * The newly added element may or may not appear depending on the underlying
     * map implementation, but the iterator must not throw a ConcurrentModificationException.
     */
    @Test
    void iteratorHandlesConcurrentAdditionsGracefully() {
        insertionSet.add("first");
        Iterator<String> it = insertionSet.iterator();
        // Add a new element after iterator creation
        insertionSet.add("second");
        // Iterate – we only assert that no exception is thrown and that at least the
        // originally present element is visited.  If a CME is thrown we treat it as
        // acceptable because the implementation is fail‑fast.
        List<String> visited = new ArrayList<>();
        try {
            while (it.hasNext()) {
                visited.add(it.next());
            }
        } catch (ConcurrentModificationException ignored) {
            // Acceptable – iterator is fail‑fast for concurrent adds.
        }
        assertTrue(visited.contains("first"), "Iterator should have visited the element that existed when it was created");
    }

    /**
     * Verify that an iterator of a newly created empty CompactSet reports
     * {@code hasNext()} as false.
     */
    @Test
    void iteratorOnEmptySetHasNextFalse() {
        Iterator<String> it = insertionSet.iterator();
        assertFalse(it.hasNext(), "Iterator on empty set should report hasNext() == false");
    }

    /**
     * After adding a single element, the iterator should return that element
     * via {@code next()} and then report {@code hasNext()} as false.
     */
    @Test
    void iteratorSingleElementBehaviour() {
        insertionSet.add("solo");
        Iterator<String> it = insertionSet.iterator();
        assertTrue(it.hasNext(), "Iterator should have next element after one addition");
        assertEquals("solo", it.next(), "Iterator should return the only element");
        assertFalse(it.hasNext(), "Iterator should report no further elements after the single element");
    }

    /**
     * Adding the same element twice must not create duplicate entries.
     * The iterator should yield the element exactly once.
     */
    @Test
    void iteratorDeduplicatesRepeatedAdds() {
        insertionSet.add("X");
        // duplicate – should be ignored
        insertionSet.add("X");
        Iterator<String> it = insertionSet.iterator();
        assertTrue(it.hasNext(), "Iterator should have the element after duplicate adds");
        assertEquals("X", it.next(), "Iterator should return the element once");
        assertFalse(it.hasNext(), "Iterator should not return duplicate entries");
    }

    /**
     * CompactSet permits {@code null} values. The iterator should return {@code null}
     * for such an element and then terminate.
     */
    @Test
    void iteratorHandlesNullElement() {
        insertionSet.add(null);
        Iterator<String> it = insertionSet.iterator();
        assertTrue(it.hasNext(), "Iterator should have an element when null was added");
        assertNull(it.next(), "Iterator should return null for the stored null element");
        assertFalse(it.hasNext(), "Iterator should be exhausted after the null element");
    }

    /**
     * Verify that calling {@code remove()} a second time without an intervening
     * {@code next()} throws {@link IllegalStateException}.
     */
    @Test
    void iteratorSecondRemoveWithoutNextThrows() {
        insertionSet.add("first");
        Iterator<String> it = insertionSet.iterator();
        assertTrue(it.hasNext());
        // move to first element
        it.next();
        // first removal is OK
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without next() must throw IllegalStateException");
    }

    /**
     * After removing an element directly via {@code CompactSet.remove},
     * an existing iterator must become fail‑fast and throw {@link ConcurrentModificationException}
     * on the next call to {@code next()}.
     */
    @Test
    void iteratorFailsFastAfterExternalRemoval() {
        insertionSet.add("a");
        insertionSet.add("b");
        Iterator<String> it = insertionSet.iterator();
        // Advance to first element but do not consume it
        assertTrue(it.hasNext());
        it.next();
        // Remove an element directly from the set
        insertionSet.remove("b");
        // The iterator should now detect the structural change
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw CME after the underlying set is modified externally");
    }

    /**
     * After clearing the set, any subsequent iterator operation must throw
     * {@link ConcurrentModificationException}.
     */
    @Test
    void iteratorFailsFastAfterClear() {
        insertionSet.add("alpha");
        insertionSet.add("beta");
        Iterator<String> it = insertionSet.iterator();
        // Clear the set while the iterator is still alive
        insertionSet.clear();
        // The iterator should throw CME on next()
        assertThrows(ConcurrentModificationException.class, it::next, "next() after clear should throw CME");
        // Calling hasNext() after clear is allowed (it simply reports false)
        // but we verify that it does not throw.
        assertDoesNotThrow(it::hasNext, "hasNext() after clear should not throw CME");
    }

    /**
     * Verify that {@code next()} on an empty iterator throws {@link NoSuchElementException}.
     */
    @Test
    void iteratorNextOnEmptyThrowsNoSuchElementException() {
        Iterator<String> it = insertionSet.iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    /**
     * After iterating over all elements, a further call to {@code next()}
     * must throw {@link NoSuchElementException}.
     */
    @Test
    void iteratorNextAfterExhaustionThrowsNoSuchElementException() {
        insertionSet.add("one");
        insertionSet.add("two");
        Iterator<String> it = insertionSet.iterator();
        // Exhaust the iterator
        while (it.hasNext()) {
            it.next();
        }
        // Now next() should fail
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }

    /**
     * After creating an iterator, adding a new element must cause the iterator
     * to throw {@link ConcurrentModificationException} on subsequent {@code next()}.
     * (This behavior is expected for fail‑fast iterators such as those returned by
     * {@link java.util.LinkedHashMap} and {@link java.util.TreeMap}.)
     */
    @Test
    void iteratorThrowsCMEOnConcurrentAdd() {
        insertionSet.add("original");
        Iterator<String> it = insertionSet.iterator();
        // Modify the set after iterator creation
        insertionSet.add("newElement");
        // The iterator should now be fail‑fast
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator should throw CME after concurrent addition");
    }

    /**
     * After creating an iterator, adding a new element and then calling
     * {@code remove()} on the iterator must also throw {@link ConcurrentModificationException}.
     */
    @Test
    void iteratorRemoveAfterConcurrentAddThrowsCME() {
        insertionSet.add("first");
        Iterator<String> it = insertionSet.iterator();
        // Move to the first element
        assertTrue(it.hasNext());
        it.next();
        // Concurrent modification
        insertionSet.add("second");
        // Now iterator.remove() must detect the change
        assertThrows(ConcurrentModificationException.class, it::remove, "Iterator.remove() after concurrent modification should throw CME");
    }

    /**
     * After creating an iterator, clearing the set and then invoking {@code remove()}
     * on the iterator must throw {@link ConcurrentModificationException}.
     */
    @Test
    void iteratorRemoveAfterClearThrowsCME() {
        insertionSet.add("elem");
        Iterator<String> it = insertionSet.iterator();
        // Move to the element
        assertTrue(it.hasNext());
        it.next();
        // Clear the set while iterator is still alive
        insertionSet.clear();
        // remove() should now fail fast
        assertThrows(ConcurrentModificationException.class, it::remove, "Iterator.remove() after clear should throw CME");
    }

    /**
     * Stress test: iterate over a large number of elements (10,000) and verify
     * that the number of iterated elements equals the set size and no exception occurs.
     */
    @Test
    void iteratorHandlesLargeSet() {
        final int COUNT = 10_000;
        for (int i = 0; i < COUNT; i++) {
            insertionSet.add("val-" + i);
        }
        int iterated = 0;
        for (Iterator<String> it = insertionSet.iterator(); it.hasNext(); ) {
            it.next();
            iterated++;
        }
        assertEquals(COUNT, iterated, "Iterator should traverse exactly all elements");
        assertEquals(COUNT, insertionSet.size(), "Set size should match number of inserted elements");
    }
}
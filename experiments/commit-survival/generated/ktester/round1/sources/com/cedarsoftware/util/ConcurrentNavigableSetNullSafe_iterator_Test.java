package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.Iterator;
import java.util.NavigableSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_iterator_Test {

    /**
     * The set under test – created fresh for each test method.
     */
    private NavigableSet<String> set;

    /**
     * Populate a fresh {@link ConcurrentNavigableSetNullSafe} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentNavigableSetNullSafe<>();
        // Elements are added in unsorted order to ensure the iterator really sorts them.
        set.add("banana");
        set.add(null);
        set.add("apple");
        set.add("cherry");
    }

    /**
     * Clear the reference after each test (helps GC and isolates tests).
     */
    @AfterEach
    void teardownAfterEach() {
        set.clear();
        set = null;
    }

    /**
     * Verify that the iterator returns elements in the natural order with {@code null} last.
     */
    @Test
    void iteratorReturnsElementsInAscendingOrderIncludingNull() {
        // Given – the set is already populated in {@link #setupBeforeEach()}.
        // When
        Iterator<String> it = set.iterator();
        // Then – natural ordering (String implements Comparable) places null after all non‑null values.
        assertTrue(it.hasNext());
        assertEquals("apple", it.next());
        assertTrue(it.hasNext());
        assertEquals("banana", it.next());
        assertTrue(it.hasNext());
        assertEquals("cherry", it.next());
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Verify that {@code remove()} on the iterator removes the current element from the set.
     */
    @Test
    void iteratorRemoveDeletesCurrentElement() {
        // Given
        Iterator<String> it = set.iterator();
        // When – iterate until we encounter "banana" and remove it via the iterator.
        while (it.hasNext()) {
            String value = it.next();
            if ("banana".equals(value)) {
                // remove the element that was just returned
                it.remove();
                break;
            }
        }
        // Then – the set no longer contains "banana" and its size is reduced by one.
        assertFalse(set.contains("banana"));
        assertEquals(3, set.size());
        // Verify the remaining order (null should still be last).
        Iterator<String> verifyIt = set.iterator();
        assertEquals("apple", verifyIt.next());
        assertEquals("cherry", verifyIt.next());
        assertNull(verifyIt.next());
        assertFalse(verifyIt.hasNext());
    }

    /**
     * Ensure that calling {@code remove()} without a preceding {@code next()} throws the expected exception.
     */
    @Test
    void iteratorRemoveWithoutNextThrowsIllegalStateException() {
        // Given
        Iterator<String> it = set.iterator();
        // When / Then – remove before any next() call should raise IllegalStateException.
        assertThrows(IllegalStateException.class, it::remove);
    }

    /**
     * Verify that multiple calls to {@code hasNext()} do not advance the iterator.
     */
    @Test
    void iteratorHasNextIdempotent() {
        // Given
        Iterator<String> it = set.iterator();
        // When
        assertTrue(it.hasNext());
        // second call should still be true
        assertTrue(it.hasNext());
        assertEquals("apple", it.next());
        // Then – subsequent hasNext calls continue to behave correctly.
        assertTrue(it.hasNext());
        assertEquals("banana", it.next());
        assertTrue(it.hasNext());
        assertEquals("cherry", it.next());
        assertTrue(it.hasNext());
        assertNull(it.next());
        assertFalse(it.hasNext());
        // idempotent after exhaustion
        assertFalse(it.hasNext());
    }

    /**
     * Empty set: hasNext() is false and next() throws NoSuchElementException.
     */
    @Test
    void iteratorOnEmptySetBehavesCorrectly() {
        // Setup an empty set
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        Iterator<String> it = empty.iterator();
        assertFalse(it.hasNext(), "Iterator should report no next element for an empty set");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator must throw NoSuchElementException");
    }

    /**
     * Single element set: hasNext() true, next() returns element, then hasNext() false.
     */
    @Test
    void iteratorSingleElement() {
        NavigableSet<String> single = new ConcurrentNavigableSetNullSafe<>();
        single.add("alpha");
        Iterator<String> it = single.iterator();
        assertTrue(it.hasNext(), "hasNext() should be true before consuming the only element");
        assertEquals("alpha", it.next(), "Iterator should return the only element present");
        assertFalse(it.hasNext(), "hasNext() should be false after the element has been consumed");
    }

    /**
     * Null element handling: iterator should return a real null after unmasking.
     */
    @Test
    void iteratorReturnsNullElement() {
        NavigableSet<String> withNull = new ConcurrentNavigableSetNullSafe<>();
        withNull.add(null);
        Iterator<String> it = withNull.iterator();
        assertTrue(it.hasNext(), "Iterator should report a next element when the set contains a null");
        assertNull(it.next(), "Iterator must unmask the internal sentinel and return a true null");
        assertFalse(it.hasNext(), "After the null element is consumed, iterator should be exhausted");
    }

    /**
     * remove() after next() deletes the element and the iterator can continue.
     */
    @Test
    void iteratorRemoveAfterNextDeletesElement() {
        NavigableSet<String> set2 = new ConcurrentNavigableSetNullSafe<>();
        set2.add("x");
        set2.add("y");
        Iterator<String> it = set2.iterator();
        // Retrieve first element ("x") and remove it via iterator
        assertEquals("x", it.next());
        it.remove();
        // Verify removal
        assertFalse(set2.contains("x"));
        assertEquals(1, set2.size());
        // Continue iteration – the remaining element should be "y"
        assertTrue(it.hasNext());
        assertEquals("y", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * remove() called before any next() must throw IllegalStateException (already covered, but kept for completeness).
     */
    @Test
    void iteratorRemoveBeforeNextThrows() {
        NavigableSet<String> someSet = new ConcurrentNavigableSetNullSafe<>();
        someSet.add("any");
        Iterator<String> it = someSet.iterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must propagate IllegalStateException");
    }

    /**
     * Natural ordering with multiple unsorted insertions.
     */
    @Test
    void iteratorNaturalOrderMultipleElements() {
        NavigableSet<String> unordered = new ConcurrentNavigableSetNullSafe<>();
        unordered.add("c");
        unordered.add("a");
        unordered.add("b");
        Iterator<String> it = unordered.iterator();
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Removing each element during iteration results in an empty set.
     */
    @Test
    void iteratorRemoveEachElementLeavesSetEmpty() {
        NavigableSet<String> numbers = new ConcurrentNavigableSetNullSafe<>();
        numbers.add("1");
        numbers.add("2");
        numbers.add("3");
        Iterator<String> it = numbers.iterator();
        while (it.hasNext()) {
            // advance to current element
            it.next();
            // delete it
            it.remove();
        }
        assertTrue(numbers.isEmpty(), "All elements should have been removed, leaving the set empty");
        assertFalse(it.hasNext(), "Iterator must report no further elements after removal of all entries");
    }

    /**
     * When the internal set reference is null, iterator() should throw NullPointerException.
     */
    @Test
    void iteratorWithNullInternalSetThrowsNPE() throws Exception {
        // Create an instance using the public constructor
        ConcurrentNavigableSetNullSafe<String> broken = new ConcurrentNavigableSetNullSafe<>();
        // Use reflection to set the private field 'internalSet' to null
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(broken, null);
        // Expect NPE when calling iterator()
        assertThrows(NullPointerException.class, broken::iterator, "Calling iterator() on a set with a null internalSet must throw NullPointerException");
    }
}

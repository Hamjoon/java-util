package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CompactSet_iterator_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh CompactSet for each test and populate it with three distinct elements
        set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals(3, set.size(), "Pre‑condition: set should contain three elements");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required but keeps the pattern clean
        set = null;
    }

    // ---------- Insertion order ----------
    private static Stream<Arguments> insertionOrderProvider() {
        return Stream.of(Arguments.of(List.of("apple", "banana", "cherry")));
    }

    // ---------- Sorted order ----------
    private static Stream<Arguments> sortedOrderProvider() {
        return Stream.of(Arguments.of(List.of("delta", "alpha", "charlie", "bravo")));
    }

    @Test
    void iteratorShouldTraverseAllElements() {
        // GIVEN a set with three known elements (added in @BeforeEach)
        // WHEN we obtain an iterator and walk through it
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // THEN the iterator should have visited exactly the three elements, order is not guaranteed
        assertEquals(3, iterated.size(), "Iterator should have visited three elements");
        assertTrue(iterated.containsAll(List.of("alpha", "beta", "gamma")), "Iterator must contain all elements that were added to the set");
    }

    @Test
    void iteratorRemoveShouldDeleteElementsFromSet() {
        // GIVEN an iterator positioned at the first element
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext(), "Iterator must have at least one element");
        String first = it.next();
        // WHEN we remove that element via the iterator
        it.remove();
        // THEN the set should no longer contain the removed element and size should decrease
        assertEquals(2, set.size(), "Set size should decrease after iterator removal");
        assertFalse(set.contains(first), "Removed element must no longer be present in the set");
    }

    @Test
    void iteratorRemoveWithoutNextShouldThrowIllegalStateException() {
        // GIVEN a fresh iterator
        Iterator<String> it = set.iterator();
        // WHEN remove is called before next()
        // THEN an IllegalStateException is expected
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    @Test
    void iteratorRemoveTwiceWithoutNextShouldThrowIllegalStateException() {
        // GIVEN an iterator that has called next() once
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        it.next();
        // first removal is legal
        it.remove();
        // WHEN remove is called again without an intervening next()
        // THEN an IllegalStateException is expected
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() twice without an intervening next() must throw IllegalStateException");
    }

    @Test
    void clearSetViaIteratorShouldLeaveSetEmpty() {
        // GIVEN a set with three elements (already prepared)
        // WHEN we clear it using the iterator's remove() method
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        // THEN the set must be empty
        assertTrue(set.isEmpty(), "Set should be empty after removing all elements via iterator");
        assertEquals(0, set.size(), "Set size must be zero after iterator‑based clear");
    }

    // ---------- Empty set iterator ----------
    @Test
    void emptySetIteratorBehavior() {
        // GIVEN an empty CompactSet
        CompactSet<String> empty = new CompactSet<>();
        assertTrue(empty.isEmpty(), "Pre‑condition: set must be empty");
        // WHEN we obtain an iterator
        Iterator<String> it = empty.iterator();
        // THEN hasNext() is false and next() throws NoSuchElementException
        assertFalse(it.hasNext(), "Iterator on empty set must report no next element");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on empty iterator must throw NoSuchElementException");
    }

    @ParameterizedTest(name = "Insertion order iterator returns elements in the order they were added")
    @MethodSource("insertionOrderProvider")
    void nonEmptySetIterator_InsertionOrder(List<String> initialElements) {
        // Build a CompactSet with explicit insertion ordering
        CompactSet<String> ordered = CompactSet.<String>builder().insertionOrder().build();
        ordered.addAll(initialElements);
        Iterator<String> it = ordered.iterator();
        // Verify hasNext() true for each element and false afterwards
        for (String expected : initialElements) {
            assertTrue(it.hasNext(), "hasNext() should be true before retrieving element " + expected);
            assertEquals(expected, it.next(), "Iterator should return elements in insertion order");
        }
        assertFalse(it.hasNext(), "hasNext() should be false after all elements are consumed");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }

    @ParameterizedTest(name = "Sorted order iterator returns elements in natural order")
    @MethodSource("sortedOrderProvider")
    void nonEmptySetIterator_SortedOrder(List<String> initialElements) {
        // Build a CompactSet with sorted ordering
        CompactSet<String> sorted = CompactSet.<String>builder().sortedOrder().build();
        sorted.addAll(initialElements);
        // Expected order is natural (lexicographic) sort
        List<String> expected = new ArrayList<>(initialElements);
        expected.sort(Comparator.naturalOrder());
        Iterator<String> it = sorted.iterator();
        for (String exp : expected) {
            assertTrue(it.hasNext(), "hasNext() should be true before element " + exp);
            assertEquals(exp, it.next(), "Iterator should return elements in sorted order");
        }
        assertFalse(it.hasNext(), "Iterator should be exhausted after all elements");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after iterator is exhausted must throw NoSuchElementException");
    }

    // ---------- IteratorRemoveSupported ----------
    @Test
    void iteratorRemoveSupported_RemovesSpecificElement() {
        // GIVEN a set with three elements
        CompactSet<String> cs = new CompactSet<>();
        cs.addAll(List.of("x", "y", "z"));
        assertEquals(3, cs.size());
        // WHEN we iterate to "y" and call remove()
        Iterator<String> it = cs.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("y".equals(val)) {
                it.remove();
                break;
            }
        }
        // THEN the set size is 2 and "y" is no longer present
        assertEquals(2, cs.size(), "Size after removal should be 2");
        assertFalse(cs.contains("y"), "Set must not contain the removed element");
        // Ensure remaining elements are still iterable
        List<String> remaining = new ArrayList<>();
        cs.iterator().forEachRemaining(remaining::add);
        assertTrue(remaining.containsAll(List.of("x", "z")));
    }

    // ---------- ConcurrentModificationException ----------
    @Test
    void iteratorDetectsConcurrentModification() {
        // GIVEN a set with three integer elements (using String representation for simplicity)
        CompactSet<Integer> cs = new CompactSet<>();
        cs.addAll(List.of(1, 2, 3));
        // Obtain iterator
        Iterator<Integer> it = cs.iterator();
        // Modify the set directly after iterator creation
        cs.add(4);
        // THEN the next call on the iterator must throw CME
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must detect structural modification and throw ConcurrentModificationException");
    }

    // ---------- Multiple iterators independence ----------
    @Test
    void multipleIteratorsIndependence() {
        // GIVEN a set with three elements
        CompactSet<String> cs = new CompactSet<>();
        cs.addAll(List.of("a", "b", "c"));
        // Obtain two independent iterators
        Iterator<String> it1 = cs.iterator();
        Iterator<String> it2 = cs.iterator();
        // Advance each iterator step by step and verify they stay in sync but independent
        assertEquals("a", it1.next(), "First iterator first element");
        assertEquals("a", it2.next(), "Second iterator first element");
        assertEquals("b", it1.next(), "First iterator second element");
        assertEquals("b", it2.next(), "Second iterator second element");
        // After both have consumed all elements, both should be exhausted
        assertFalse(it1.hasNext(), "First iterator should be exhausted");
        assertFalse(it2.hasNext(), "Second iterator should be exhausted");
    }

    // ---------- Case insensitive iterator ----------
    @Test
    void caseInsensitiveIteratorDeduplicatesCaseVariants() {
        // GIVEN a case‑insensitive CompactSet
        CompactSet<String> cs = CompactSet.<String>builder().caseSensitive(// make it case‑insensitive
        false).insertionOrder().build();
        // Add elements with differing case
        cs.addAll(List.of("Apple", "banana", "APPLE"));
        // The set should have collapsed the two Apple variants
        assertEquals(2, cs.size(), "Case‑insensitive set should contain only two distinct elements");
        // Verify iterator order: first occurrence ("Apple") then "banana"
        Iterator<String> it = cs.iterator();
        List<String> iterated = new ArrayList<>();
        it.forEachRemaining(iterated::add);
        // The first element should be either "Apple" or "APPLE" (the one stored internally)
        assertTrue(iterated.get(0).equalsIgnoreCase("Apple"), "First element must be the Apple variant");
        assertEquals("banana", iterated.get(1), "Second element must be 'banana'");
    }

    // ---------- Iterator hasNext idempotent ----------
    @Test
    void iteratorHasNextIdempotent() {
        CompactSet<String> cs = new CompactSet<>();
        cs.add("only");
        Iterator<String> it = cs.iterator();
        // Repeated hasNext() before next()
        assertTrue(it.hasNext(), "hasNext() should be true before first next()");
        assertTrue(it.hasNext(), "hasNext() must be idempotent (still true)");
        assertTrue(it.hasNext(), "hasNext() must stay true until next() is called");
        // Consume the single element
        assertEquals("only", it.next(), "next() should return the sole element");
        // After consumption, repeated hasNext() must be false
        assertFalse(it.hasNext(), "hasNext() should be false after element consumed");
        assertFalse(it.hasNext(), "hasNext() must remain false on subsequent calls");
    }

    // ---------- Null internal map ----------
    @Test
    void iteratorWhenInternalMapIsNullThrowsNPE() throws Exception {
        // GIVEN a valid CompactSet
        CompactSet<String> cs = new CompactSet<>();
        cs.add("test");
        // Use reflection to corrupt the private 'map' field
        Field mapField = CompactSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // set to null to simulate corruption
        mapField.set(cs, null);
        // WHEN iterator() is invoked, THEN a NullPointerException is expected
        assertThrows(NullPointerException.class, cs::iterator, "Calling iterator() on a CompactSet with a null internal map must throw NullPointerException");
    }
}
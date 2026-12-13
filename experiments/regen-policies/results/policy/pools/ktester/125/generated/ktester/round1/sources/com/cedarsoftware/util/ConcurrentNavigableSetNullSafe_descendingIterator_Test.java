package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_descendingIterator_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared after each test to avoid cross‑test contamination
        set.clear();
    }

    private static Stream<Arguments> provideStringDescendingOrder() {
        return Stream.of(
                Arguments.of(List.of("a", "b", "c"), List.of("c", "b", "a")),
                Arguments.of(List.of("apple", "banana", "cherry"), List.of("cherry", "banana", "apple"))
        );
    }

    @Test
    void descendingIteratorTraversesInReverseNaturalOrderIncludingNull() {
        // Arrange
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        // null is allowed
        set.add(null);
        // Act
        Iterator<String> descending = set.descendingIterator();
        // Assert – expected reverse order: null, "cherry", "banana", "apple"
        assertTrue(descending.hasNext());
        assertNull(descending.next());
        assertTrue(descending.hasNext());
        assertEquals("cherry", descending.next());
        assertTrue(descending.hasNext());
        assertEquals("banana", descending.next());
        assertTrue(descending.hasNext());
        assertEquals("apple", descending.next());
        assertFalse(descending.hasNext());
    }

    @Test
    void descendingIteratorRemoveDeletesElementsFromUnderlyingSet() {
        // Arrange
        set.add("first");
        set.add("second");
        set.add("third");
        // Act
        Iterator<String> descending = set.descendingIterator();
        // Remove the first element returned by the descending iterator ("third")
        assertTrue(descending.hasNext());
        assertEquals("third", descending.next());
        descending.remove();
        // Verify that the element was removed from the set
        assertEquals(2, set.size());
        assertFalse(set.contains("third"));
        assertTrue(set.contains("first"));
        assertTrue(set.contains("second"));
        // Continue iteration to ensure iterator remains functional
        assertTrue(descending.hasNext());
        assertEquals("second", descending.next());
        // remove "second"
        descending.remove();
        assertEquals(1, set.size());
        assertFalse(set.contains("second"));
        assertTrue(set.contains("first"));
    }

    @Test
    void descendingIteratorRespectsCustomComparator() {
        // Arrange – comparator based on string length (null treated as length 0)
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        set.add("kiwi");
        // length 5
        set.add("apple");
        // length 6
        set.add("banana");
        // length 0
        set.add(null);
        // Ascending order (by length) would be: null, kiwi, apple, banana
        // Descending order should be the reverse: banana, apple, kiwi, null
        Iterator<String> descending = set.descendingIterator();
        assertTrue(descending.hasNext());
        assertEquals("banana", descending.next());
        assertTrue(descending.hasNext());
        assertEquals("apple", descending.next());
        assertTrue(descending.hasNext());
        assertEquals("kiwi", descending.next());
        assertTrue(descending.hasNext());
        assertNull(descending.next());
        assertFalse(descending.hasNext());
    }

    @Test
    void descendingIteratorHasNextBehavesCorrectlyWhenEmpty() {
        // The set is empty at this point
        Iterator<String> descending = set.descendingIterator();
        assertFalse(descending.hasNext());
        assertThrows(java.util.NoSuchElementException.class, descending::next);
    }

    // ---------- Empty Set ----------
    @Test
    void descendingIteratorEmptySetHasNextIsFalse() {
        Iterator<String> it = set.descendingIterator();
        assertFalse(it.hasNext(), "hasNext() should return false for an empty set");
    }

    @Test
    void descendingIteratorEmptySetNextThrowsNoSuchElementException() {
        Iterator<String> it = set.descendingIterator();
        assertThrows(NoSuchElementException.class, it::next, "next() on an empty iterator must throw NoSuchElementException");
    }

    // ---------- Descending Order ----------
    @ParameterizedTest
    @MethodSource("provideStringDescendingOrder")
    void descendingIteratorStringOrder(List<String> elements, List<String> expected) {
        elements.forEach(set::add);
        Iterator<String> it = set.descendingIterator();
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(expected, actual);
    }

    @Test
    void descendingIteratorIntegerOrder() {
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3));
        Iterator<Integer> it = intSet.descendingIterator();
        List<Integer> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }
        assertEquals(List.of(3, 2, 1), actual);
    }

    // ---------- Single Element Set ----------
    @Test
    void descendingIteratorSingleElement() {
        set.add("only");
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext(), "hasNext() should be true before the only element");
        assertEquals("only", it.next(), "next() should return the sole element");
        assertFalse(it.hasNext(), "hasNext() should be false after the element has been consumed");
    }

    // ---------- Remove Operation ----------
    @Test
    void descendingIteratorRemoveReducesSize() {
        set.addAll(Arrays.asList("x", "y", "z"));
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertEquals("z", it.next());
        it.remove();
        assertEquals(2, set.size());
        assertFalse(set.contains("z"));
    }

    @Test
    void descendingIteratorRemoveWithoutNextThrowsIllegalStateException() {
        set.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = set.descendingIterator();
        assertThrows(IllegalStateException.class, it::remove, "Calling remove() before next() must throw IllegalStateException");
    }

    // ---------- Null Handling ----------
    @Test
    void descendingIteratorNullAndNonNullElements() {
        set.add(null);
        set.add("a");
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "null should be returned first in descending order");
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void descendingIteratorOnlyNullElementCanBeRemoved() {
        set.add(null);
        Iterator<String> it = set.descendingIterator();
        assertTrue(it.hasNext());
        assertNull(it.next());
        // remove the null entry
        it.remove();
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
        assertFalse(it.hasNext());
    }

    // ---------- Concurrent Modification (Weak Consistency) ----------
    @Test
    void descendingIteratorWeakConsistencyAllowsAdditionDuringIteration() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.descendingIterator();
        // Retrieve first element ("c")
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        // Add a new element while iterating
        set.add("d");
        // Continue iteration – the iterator must not throw CME
        assertDoesNotThrow(() -> {
            while (it.hasNext()) {
                // may or may not see "d", both are acceptable
                it.next();
            }
        });
    }

    @Test
    void descendingIteratorWeakConsistencyAllowsRemovalOfUnvisitedElement() {
        set.addAll(Arrays.asList("a", "b", "c"));
        Iterator<String> it = set.descendingIterator();
        // Remove "a" directly before iterator reaches it
        set.remove("a");
        // Iterate through remaining elements; no CME should be thrown
        List<String> visited = new ArrayList<>();
        while (it.hasNext()) {
            visited.add(it.next());
        }
        // "a" should not appear in the visited list
        assertFalse(visited.contains("a"));
        // The iterator should have visited "c" and "b"
        assertEquals(List.of("c", "b"), visited);
    }

    // ---------- Type Safety ----------
    @Test
    void descendingIteratorTypeSafetyViolationThrowsClassCastException() throws Exception {
        // Create a raw ConcurrentSkipListSet containing an Integer
        ConcurrentSkipListSet rawSet = new ConcurrentSkipListSet();
        // Integer element
        rawSet.add(42);
        // Instantiate a ConcurrentNavigableSetNullSafe<String> using the default constructor
        ConcurrentNavigableSetNullSafe<String> unsafeSet = new ConcurrentNavigableSetNullSafe<>();
        // Inject the raw set via reflection
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(unsafeSet, rawSet);
        // Obtain the descending iterator and trigger the cast
        Iterator<String> it = unsafeSet.descendingIterator();
        assertThrows(ClassCastException.class, it::next, "Iterating over a set containing an element of the wrong type must throw ClassCastException");
    }
}
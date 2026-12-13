package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_iterator_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentNavigableSetNullSafe<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that a later test cannot be affected.
        if (set != null) {
            set.clear();
        }
    }

    /**
     * Verify that the iterator returns elements in natural order and correctly
     * unmasks a {@code null} element.
     */
    @Test
    void iterator_NaturalOrder_WithNull() {
        // Arrange
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));
        assertTrue(set.add("cherry"));
        // Act
        Iterator<String> it = set.iterator();
        // Assert – natural (lexicographic) order, {@code null} is the last element
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
        // The set itself should remain unchanged
        assertEquals(4, set.size());
        assertTrue(set.contains(null));
    }

    /**
     * Verify iterator order when a custom comparator is supplied.
     */
    @Test
    void iterator_WithCustomComparator() {
        // Use a comparator that orders strings by length, treating {@code null} as length 0.
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // Arrange
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        // Act
        Iterator<String> it = set.iterator();
        // Assert – order defined by length, {@code null} first
        // length 0
        assertNull(it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 5
        assertEquals("apple", it.next());
        // length 6
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Verify that {@code Iterator.remove()} removes the element from the underlying set.
     */
    @Test
    void iterator_RemoveElements() {
        // Arrange
        assertTrue(set.add("alpha"));
        assertTrue(set.add("beta"));
        assertTrue(set.add(null));
        assertEquals(3, set.size());
        // Act
        Iterator<String> it = set.iterator();
        // Remove the first element ("alpha")
        assertEquals("alpha", it.next());
        it.remove();
        // Remove the {@code null} element (which is now the last element)
        while (it.hasNext()) {
            String next = it.next();
            if (next == null) {
                it.remove();
                break;
            }
        }
        // Assert – set now contains only "beta"
        assertEquals(1, set.size());
        assertTrue(set.contains("beta"));
        assertFalse(set.contains("alpha"));
        assertFalse(set.contains(null));
    }

    /**
     * Verify iterator behavior on an empty set.
     */
    @Test
    void iterator_EmptySet() {
        // The set is freshly created and empty.
        Iterator<String> it = set.iterator();
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iterator_SingleElementTraversal() {
        // Single non‑null element
        assertTrue(set.add("alpha"));
        Iterator<String> it = set.iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iterator_MultipleElementsOrderedTraversal() {
        // Natural ordering without nulls
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList("apple", "banana", "cherry"), collected);
    }

    @Test
    void iterator_NullElementHandling() {
        // Verify that a masked null is unmasked correctly and order is preserved.
        assertTrue(set.add("first"));
        assertTrue(set.add(null));
        assertTrue(set.add("third"));
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertNull(it.next());
        assertEquals("third", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_RemoveBeforeNext_IllegalStateException() {
        Iterator<String> it = set.iterator();
        assertThrows(IllegalStateException.class, it::remove);
    }

    @Test
    void iterator_WeakConsistency_WithConcurrentAdditions() {
        // Add an initial element and obtain an iterator.
        assertTrue(set.add("alpha"));
        Iterator<String> it = set.iterator();
        // Mutate the set after iterator creation.
        assertTrue(set.add("beta"));
        // The iterator must not throw CME and must still return the element that existed at creation.
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        // The iterator may or may not see "beta". We only assert that it does not throw.
        // If it does see "beta", the test still passes.
        if (it.hasNext()) {
            assertEquals("beta", it.next());
        }
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_RemoveMultipleElements() {
        assertTrue(set.add("one"));
        assertTrue(set.add("two"));
        assertTrue(set.add("three"));
        Iterator<String> it = set.iterator();
        while (it.hasNext()) {
            // advance
            it.next();
            // remove current element
            it.remove();
        }
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    void iterator_WithReverseComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        set = new ConcurrentNavigableSetNullSafe<>(reverse);
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        Iterator<String> it = set.iterator();
        assertEquals("c", it.next());
        assertEquals("b", it.next());
        assertEquals("a", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_AfterClearOperation() {
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        Iterator<String> it = set.iterator();
        // Clear while iterator is still alive.
        set.clear();
        // The iterator should continue to return the snapshot it captured.
        List<String> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        // Snapshot may contain "x" and "y" (order is natural).
        assertTrue(snapshot.containsAll(Arrays.asList("x", "y")));
        // The underlying set is now empty.
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    void iterator_TypeSafety_WithIntegerElements() {
        // Use a set typed to Integer.
        ConcurrentNavigableSetNullSafe<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(intSet.add(1));
        assertTrue(intSet.add(2));
        assertTrue(intSet.add(3));
        Iterator<Integer> it = intSet.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), collected);
    }

    @Test
    void iterator_BehaviorAfterExternalRemoval() {
        assertTrue(set.add("m"));
        assertTrue(set.add("n"));
        Iterator<String> it = set.iterator();
        // Remove "m" directly from the set before iterator reaches it.
        assertTrue(set.remove("m"));
        // The iterator should now return only "n".
        assertTrue(it.hasNext());
        assertEquals("n", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void iterator_TypeMismatchException_UsingReflection() throws Exception {
        // Create a set that is declared to hold Strings.
        ConcurrentNavigableSetNullSafe<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        // Bypass type safety and inject an Integer into the private internalSet.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        NavigableSet<Object> internal = (NavigableSet<Object>) internalSetField.get(stringSet);
        // The internal set is a ConcurrentSkipListSet; it accepts any Object.
        // Insert an Integer directly.
        internal.add(42);
        // Obtain the wrapper iterator and attempt to read the element.
        Iterator<String> it = stringSet.iterator();
        // The first call to next() should attempt to cast the Integer to String
        // and therefore throw a ClassCastException.
        assertThrows(ClassCastException.class, it::next);
    }
}

package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_2_Test {

    private static Stream<Arguments> basicDelegationProvider() {
        return Stream.of(// fromElement = "b" -> ["b","c","d"]
        Arguments.of("b", "bcd"), // fromElement = "c" -> ["c","d"]
        Arguments.of("c", "cd"), // fromElement = "e" -> empty
        Arguments.of("e", "empty"), // fromElement = "0" -> full set
        Arguments.of("0", "full"));
    }

    private static Stream<Arguments> integerTailSetProvider() {
        return Stream.of(// between 3 and 5
        Arguments.of(4, List.of(5, 7)), // exact match
        Arguments.of(5, List.of(5, 7)), // greater than max
        Arguments.of(8, List.of()), // less than min
        Arguments.of(0, List.of(1, 3, 5, 7)));
    }

    /**
     * Verify that {@code tailSet(E)} returns a view that contains all elements
     * greater than or equal to the supplied element when the set uses the
     * natural ordering (null is treated as the greatest element).
     */
    @Test
    void testTailSetWithNaturalOrdering() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add("cherry"));
        assertTrue(set.add(null));
        // The natural order iterator is: apple, banana, cherry, null
        // inclusive by definition
        SortedSet<String> tail = set.tailSet("banana");
        // The tail set should contain banana, cherry, null (in that order)
        assertEquals(3, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
        // Mutating the view must affect the original set
        assertTrue(tail.remove("cherry"));
        assertFalse(set.contains("cherry"));
        assertEquals(2, tail.size());
        assertEquals(3, set.size());
    }

    /**
     * Verify that {@code tailSet(E)} works correctly when a custom comparator
     * is supplied. The comparator orders strings by length, treating {@code null}
     * as length {@code 0}, which makes {@code null} the smallest element.
     */
    @Test
    void testTailSetWithLengthComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        assertTrue(set.add("kiwi"));
        // length 5
        assertTrue(set.add("apple"));
        // length 6
        assertTrue(set.add("banana"));
        // length 0
        assertTrue(set.add(null));
        // Expected iterator order: null, kiwi, apple, banana
        // inclusive
        SortedSet<String> tail = set.tailSet("apple");
        // Should contain "apple" and "banana" only
        assertEquals(2, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
        // Verify that the original set still contains the earlier elements
        assertTrue(set.contains(null));
        assertTrue(set.contains("kiwi"));
    }

    /**
     * When {@code null} is the highest element (natural ordering), a tail set
     * starting from {@code null} must contain only {@code null}.
     */
    @Test
    void testTailSetFromNullElement() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("apple");
        set.add("banana");
        set.add(null);
        // inclusive
        SortedSet<String> tail = set.tailSet(null);
        assertEquals(1, tail.size());
        assertTrue(tail.contains(null));
        Iterator<String> it = tail.iterator();
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    /**
     * Ensure that the view returned by {@code tailSet(E)} reflects subsequent
     * modifications to the backing set (additions and removals).
     */
    @Test
    void testTailSetReflectsBackingSetChanges() {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 5; i++) {
            set.add(i);
        }
        // set = [1,2,3,4,5]
        // should be [3,4,5]
        SortedSet<Integer> tail = set.tailSet(3);
        assertEquals(3, tail.size());
        // Add a new element that belongs to the tail view
        assertTrue(set.add(6));
        assertTrue(tail.contains(6));
        assertEquals(4, tail.size());
        // Remove an element via the view
        assertTrue(tail.remove(4));
        assertFalse(set.contains(4));
        assertEquals(3, tail.size());
        // 1,2,3,5,6 -> size 5? Wait we removed 4, added 6 => size 5
        assertEquals(4, set.size());
        // Verify final content
        assertTrue(set.containsAll(List.of(1, 2, 3, 5, 6)));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => fromElement=''{0}'', expected=''{1}''")
    @MethodSource("basicDelegationProvider")
    void testTailSetBasicDelegation(String fromElement, String expectedDescription) {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of("a", "b", "c", "d"));
        // The method under test
        SortedSet<String> tail = set.tailSet(fromElement);
        switch(expectedDescription) {
            case "empty":
                assertTrue(tail.isEmpty(), "Expected an empty tail set");
                break;
            case "full":
                assertEquals(Set.of("a", "b", "c", "d"), new HashSet<>(tail));
                break;
            case "bcd":
                assertEquals(List.of("b", "c", "d"), new ArrayList<>(tail));
                break;
            case "cd":
                assertEquals(List.of("c", "d"), new ArrayList<>(tail));
                break;
            default:
                fail("Unexpected expected description: " + expectedDescription);
        }
    }

    @Test
    void testTailSetNullArgumentThrowsNPE() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of("a", "b"));
        assertThrows(NullPointerException.class, () -> set.tailSet(null));
    }

    @Test
    void testTailSetOnEmptyBackingSetReturnsEmpty() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        SortedSet<String> tail = set.tailSet("a");
        assertTrue(tail.isEmpty(), "Tail set of an empty backing set must be empty");
    }

    // -----------------------------------------------------------------
    @Test
    void testTailSetLiveViewBehavior() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of("a", "b", "c"));
        // expected ["b","c"]
        SortedSet<String> tail = set.tailSet("b");
        assertEquals(List.of("b", "c"), new ArrayList<>(tail));
        // Add an element that belongs to the tail view
        set.add("d");
        assertEquals(List.of("b", "c", "d"), new ArrayList<>(tail));
        // Remove via the view and ensure backing set reflects it
        assertTrue(tail.remove("c"));
        assertFalse(set.contains("c"));
        assertEquals(List.of("b", "d"), new ArrayList<>(tail));
    }

    // -----------------------------------------------------------------
    @Test
    void testTailSetWhenFromElementNotPresentBetweenElements() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of("a", "c", "e"));
        // "b" not present, next greater is "c"
        SortedSet<String> tail = set.tailSet("b");
        assertEquals(List.of("c", "e"), new ArrayList<>(tail));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "fromElement=''{0}'' -> expected={1}")
    @CsvSource({ // exact match
    // less than the only element
    "x, x", // greater than the only element
    "w, x", "y, empty" })
    void testTailSetSingleElementSet(String fromElement, String expected) {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("x");
        SortedSet<String> tail = set.tailSet(fromElement);
        if ("empty".equals(expected)) {
            assertTrue(tail.isEmpty());
        } else {
            assertEquals(1, tail.size());
            assertEquals(expected, tail.first());
        }
    }

    // -----------------------------------------------------------------
    @Test
    void testTailSetWithReverseOrderComparator() {
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>(reverse);
        // order: c, b, a
        set.addAll(List.of("a", "b", "c"));
        // in reverse order "b" is >= "b"
        SortedSet<String> tail = set.tailSet("b");
        // Expected elements: "c" (greater than "b" in reverse order) and "b"
        assertEquals(List.of("c", "b"), new ArrayList<>(tail));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "from={0} -> expected={1}")
    @MethodSource("integerTailSetProvider")
    void testTailSetWithIntegers(Integer fromElement, List<Integer> expected) {
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of(1, 3, 5, 7));
        SortedSet<Integer> tail = set.tailSet(fromElement);
        assertEquals(expected, new ArrayList<>(tail));
    }

    // -----------------------------------------------------------------
    @Test
    void testTailSetTypeMismatchIntegerInStringSet() {
        // Use a raw reference so the compile‑time generic check is bypassed.
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = new ConcurrentNavigableSetNullSafe<>();
        rawSet.addAll(List.of("a", "b"));
        assertThrows(ClassCastException.class, () -> rawSet.tailSet(123));
    }

    @Test
    void testTailSetTypeMismatchRawObjectInStringSet() {
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = new ConcurrentNavigableSetNullSafe<>();
        rawSet.addAll(List.of("a", "b"));
        Object raw = new Object();
        assertThrows(ClassCastException.class, () -> rawSet.tailSet(raw));
    }

    @Test
    void testTailSetTypeMismatchLocalDateInStringSet() {
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = new ConcurrentNavigableSetNullSafe<>();
        rawSet.addAll(List.of("a", "b"));
        assertThrows(ClassCastException.class, () -> rawSet.tailSet(LocalDate.now()));
    }
}

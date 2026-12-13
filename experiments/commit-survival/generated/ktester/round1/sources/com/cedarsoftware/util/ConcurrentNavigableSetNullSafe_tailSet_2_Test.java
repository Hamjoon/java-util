package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Stream;
import java.time.LocalDate;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_2_Test {

    private static Stream<Arguments> basicDelegationProvider() {
        return Stream.of(
                Arguments.of("b", "bcd"),
                Arguments.of("c", "cd"),
                Arguments.of("e", "empty"),
                Arguments.of("0", "full"));
    }

    private static Stream<Arguments> integerTailSetProvider() {
        return Stream.of(
                Arguments.of(4, List.of(5, 7)),
                Arguments.of(5, List.of(5, 7)),
                Arguments.of(8, List.of()),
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
        SortedSet<String> tail = set.tailSet("banana");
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
        assertTrue(set.add("kiwi"));
        assertTrue(set.add("apple"));
        assertTrue(set.add("banana"));
        assertTrue(set.add(null));

        SortedSet<String> tail = set.tailSet("apple");
        assertEquals(2, tail.size());
        Iterator<String> it = tail.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());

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

        SortedSet<Integer> tail = set.tailSet(3);
        assertEquals(3, tail.size());

        assertTrue(set.add(6));
        assertTrue(tail.contains(6));
        assertEquals(4, tail.size());

        assertTrue(tail.remove(4));
        assertFalse(set.contains(4));
        assertEquals(3, tail.size());

        assertEquals(4, set.size());
        assertTrue(set.containsAll(List.of(1, 2, 3, 5, 6)));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index} => fromElement=''{0}'', expected=''{1}''")
    @MethodSource("basicDelegationProvider")
    void testTailSetBasicDelegation(String fromElement, String expectedDescription) {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of("a", "b", "c", "d"));
        SortedSet<String> tail = set.tailSet(fromElement);
        switch (expectedDescription) {
            case "empty" -> assertTrue(tail.isEmpty(), "Expected an empty tail set");
            case "full" -> assertEquals(Set.of("a", "b", "c", "d"), new HashSet<>(tail));
            case "bcd" -> assertEquals(List.of("b", "c", "d"), new ArrayList<>(tail));
            case "cd" -> assertEquals(List.of("c", "d"), new ArrayList<>(tail));
            default -> fail("Unexpected expected description: " + expectedDescription);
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
        SortedSet<String> tail = set.tailSet("b");
        assertEquals(List.of("b", "c"), new ArrayList<>(tail));

        set.add("d");
        assertEquals(List.of("b", "c", "d"), new ArrayList<>(tail));

        assertTrue(tail.remove("c"));
        assertFalse(set.contains("c"));
        assertEquals(List.of("b", "d"), new ArrayList<>(tail));
    }

    // -----------------------------------------------------------------
    @Test
    void testTailSetWhenFromElementNotPresentBetweenElements() {
        NavigableSet<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(List.of("a", "c", "e"));
        SortedSet<String> tail = set.tailSet("b");
        assertEquals(List.of("c", "e"), new ArrayList<>(tail));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "fromElement=''{0}'' -> expected={1}")
    @CsvSource({
            "x, x",
            "w, x",
            "y, empty"
    })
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
        set.addAll(List.of("a", "b", "c"));
        SortedSet<String> tail = set.tailSet("b");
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
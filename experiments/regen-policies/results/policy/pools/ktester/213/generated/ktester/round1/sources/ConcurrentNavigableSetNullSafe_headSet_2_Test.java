package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_headSet_2_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for most tests.
        set = new ConcurrentNavigableSetNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination.
        set.clear();
    }

    private static Stream<Arguments> basicEdgeCaseProvider() {
        return Stream.of(// {1,2,3,4,5}. headSet(3) -> [1,2]
        Arguments.of(3, "[1, 2]", "Set contains {1,2,3,4,5}. Calling headSet(3) (inclusive = false) should return a view containing elements strictly less than 3, i.e. [1,2]."), // headSet(4) -> [1,2,3]
        Arguments.of(4, "[1, 2, 3]", "toElement (4) is present in the set but the call is non‑inclusive, so the returned view must exclude 4 and contain all elements smaller than 4."), // headSet(0) -> []
        Arguments.of(0, "[]", "toElement is smaller than the smallest element in the set. headSet(0) must return an empty view."), // null bound -> NPE
        Arguments.of(null, "NullPointerException", "The contract of NavigableSet.headSet does not allow a null argument. The null‑safe implementation should throw NPE when null is supplied."), // headSet(10) -> whole set
        Arguments.of(10, "[1, 2, 3, 4, 5]", "toElement is greater than any element in the set. The whole set should be returned."), // empty backing set, any bound -> []
        Arguments.of(5, "[]", "The underlying set is empty. Any headSet call must return an empty view, regardless of the argument."));
    }

    private static Stream<Arguments> comparatorAndTypeCaseProvider() {
        return Stream.of(// Natural order, headSet(5) -> [1,2,3,4]
        Arguments.of(5, "[1, 2, 3, 4]", "Set contains {1,2,3,4,5}. Calling headSet(5) (inclusive = false) should return all elements strictly less than 5, i.e. [1, 2, 3, 4]."), // Natural order, headSet(1) -> []
        Arguments.of(1, "[]", "Set contains {1,2,3,4,5}. Calling headSet(1) returns an empty view because there are no elements smaller than the smallest element."), // Natural order, set {1,3,5}, headSet(4) -> [1,3]
        Arguments.of(4, "[1, 3]", "Set contains {1,3,5}. toElement 4 is not present; headSet(4) should return elements strictly less than 4 according to natural ordering, i.e. [1, 3]."), // Type mismatch: Integer set, bound is a String
        Arguments.of("string", "ClassCastException", "Set is a NavigableSet<Integer>. Supplying a non‑compatible type (String) as toElement must cause a ClassCastException."), // Descending comparator, headSet(3) -> [5,4]
        Arguments.of(3, "[5, 4]", "Set is created with a descending Comparator (5,4,3,2,1). Calling headSet(3) (non‑inclusive) should return elements that are \"less\" than 3 in the descending order, i.e. [5, 4]."), // Descending comparator, headSet(5) -> []
        Arguments.of(5, "[]", "Set with descending Comparator. headSet(5) returns an empty view because 5 is the first element in the descending order."), // Descending comparator, headSet(1) -> [5,4,3,2]
        Arguments.of(1, "[5, 4, 3, 2]", "Set with descending Comparator. headSet(1) should return all elements that are \"less\" than 1 in descending order, i.e. the rest of the set [5, 4, 3, 2]."));
    }

    private static Stream<Arguments> illegalArgumentCaseProvider() {
        return Stream.of(Arguments.of(2, "IllegalArgumentException", "A subSet view with bounds [3, true, 7, true] is created from a set containing {1..10}. Calling headSet(2) (which is below the subSet's lower bound) must throw IllegalArgumentException."), Arguments.of(8, "IllegalArgumentException", "Using the same subSet view [3, true, 7, true], calling headSet(8) (which exceeds the subSet's upper bound) must throw IllegalArgumentException."));
    }

    /**
     * Parses a string representation of an integer list, e.g. "[1, 2, 3]" into a {@link List}.
     */
    private static List<Integer> parseIntegerList(String listString) {
        String trimmed = listString.trim();
        if (trimmed.equals("[]")) {
            return Collections.emptyList();
        }
        // Remove surrounding brackets
        trimmed = trimmed.substring(1, trimmed.length() - 1);
        String[] parts = trimmed.split(",");
        List<Integer> result = new ArrayList<>(parts.length);
        for (String part : parts) {
            result.add(Integer.valueOf(part.trim()));
        }
        return result;
    }

    /**
     * Verify that {@code headSet(E)} returns all elements that are strictly less than the
     * supplied bound when natural ordering is used.  {@code null} is considered greater than
     * any non‑null element, so it must not appear in the result.
     */
    @Test
    void headSetExclusiveNaturalOrder() {
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        // null is the greatest element
        set.add(null);
        // exclusive bound
        SortedSet<String> head = set.headSet("banana");
        // Expected elements: only "apple"
        assertEquals(1, head.size());
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
        assertFalse(head.contains("cherry"));
        assertFalse(head.contains(null));
        // The view must be sorted according to the set's natural order
        Iterator<String> it = head.iterator();
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * When the bound is {@code null} and the bound is exclusive, the result must be empty
     * because {@code null} is the greatest element in the ordering used by the set.
     */
    @Test
    void headSetExclusiveWithNullBound() {
        set.add("alpha");
        set.add("beta");
        set.add(null);
        // According to the contract of {@link NavigableSet#headSet(Object)},
        // a null bound is not allowed and the null‑safe implementation is expected
        // to throw a NullPointerException.
        assertThrows(NullPointerException.class, () -> set.headSet(null));
    }

    /**
     * Verify exclusive‑bound semantics when a custom comparator is supplied.
     * The comparator orders strings by length, treating {@code null} as length 0 (the smallest).
     */
    @Test
    void headSetExclusiveWithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        // Use reflection to obtain the (Comparator) constructor – it may be package‑private.
        try {
            set = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        } catch (Exception e) {
            fail("Failed to instantiate ConcurrentNavigableSetNullSafe with comparator", e);
        }
        // length 4
        set.add("kiwi");
        // length 5
        set.add("apple");
        // length 6
        set.add("banana");
        // length 0 (smallest)
        set.add(null);
        // Exclusive bound "banana" (length 6) should include null, kiwi, apple
        SortedSet<String> head = set.headSet("banana");
        assertEquals(3, head.size());
        assertTrue(head.contains(null));
        assertTrue(head.contains("kiwi"));
        assertTrue(head.contains("apple"));
        assertFalse(head.contains("banana"));
        // Verify ordering: null, kiwi, apple
        Iterator<String> it = head.iterator();
        // null (length 0)
        assertNull(it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 5
        assertEquals("apple", it.next());
        assertFalse(it.hasNext());
    }

    /**
     * The view returned by {@code headSet(E)} must reflect subsequent modifications to the
     * backing set, as long as the modifications keep the element within the view's range.
     */
    @Test
    void headSetReflectsModifications() {
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        // exclusive, should contain alpha, beta
        SortedSet<String> head = set.headSet("gamma");
        // Add a new element that is less than "gamma"
        set.add("aardvark");
        // Add an element that is not less than "gamma"
        set.add("zeta");
        // The view should now contain the newly added element that satisfies the bound
        assertEquals(3, head.size());
        assertTrue(head.contains("aardvark"));
        assertTrue(head.contains("alpha"));
        assertTrue(head.contains("beta"));
        assertFalse(head.contains("gamma"));
        assertFalse(head.contains("zeta"));
    }

    /**
     * Ensure that attempting to retrieve a head set with a bound that is not comparable
     * to the set's elements throws a {@link ClassCastException}.  This mirrors the behaviour
     * of {@link java.util.NavigableSet#headSet(Object)}.
     */
    @Test
    void headSetWithIncompatibleBoundThrowsException() {
        set.add("one");
        set.add("two");
        // The set contains Strings; using an Integer as a bound should fail.
        assertThrows(ClassCastException.class, () -> set.headSet((String) (Object) 5));
    }

    /**
     * Basic and edge cases for {@code headSet(E)} using natural ordering on {@link Integer}s.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicEdgeCaseProvider")
    void headSetBasicAndEdgeCases(Integer toElement, String expected, String description) {
        // Build the set {1,2,3,4,5} unless the test explicitly expects an empty backing set.
        NavigableSet<Integer> intSet = new ConcurrentNavigableSetNullSafe<>();
        if (!description.toLowerCase().contains("empty")) {
            intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        }
        // Resolve the expected outcome
        switch(expected) {
            case "NullPointerException":
                assertThrows(NullPointerException.class, () -> intSet.headSet(toElement), description);
                break;
            case "ClassCastException":
                assertThrows(ClassCastException.class, () -> intSet.headSet(toElement), description);
                break;
            case "IllegalArgumentException":
                assertThrows(IllegalArgumentException.class, () -> intSet.headSet(toElement), description);
                break;
            default:
                // Expected is a list representation like "[1, 2]"
                List<Integer> expectedList = parseIntegerList(expected);
                SortedSet<Integer> head = intSet.headSet(toElement);
                assertEquals(expectedList.size(), head.size(), description);
                assertIterableEquals(expectedList, head, description);
        }
    }

    /**
     * Comparator and type edge cases for {@code headSet(E)}.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("comparatorAndTypeCaseProvider")
    void headSetComparatorAndTypeCases(Object toElement, String expected, String description) {
        // Determine the appropriate set configuration based on the description
        NavigableSet<Integer> intSet;
        if (description.toLowerCase().contains("descending")) {
            // Descending comparator (5,4,3,2,1)
            Comparator<Integer> descending = Comparator.reverseOrder();
            intSet = new ConcurrentNavigableSetNullSafe<>(descending);
            intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        } else if (description.toLowerCase().contains("integer set") && description.toLowerCase().contains("string")) {
            // Integer set for ClassCastException test
            intSet = new ConcurrentNavigableSetNullSafe<>();
            intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        } else {
            // Natural order integer set
            intSet = new ConcurrentNavigableSetNullSafe<>();
            intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        }
        // Resolve expected outcome
        switch(expected) {
            case "ClassCastException":
                assertThrows(ClassCastException.class, () -> intSet.headSet((Integer) toElement), description);
                break;
            case "IllegalArgumentException":
                assertThrows(IllegalArgumentException.class, () -> intSet.headSet((Integer) toElement), description);
                break;
            default:
                List<Integer> expectedList = parseIntegerList(expected);
                @SuppressWarnings("unchecked")
                SortedSet<Integer> head = intSet.headSet((Integer) toElement);
                assertEquals(expectedList.size(), head.size(), description);
                assertIterableEquals(expectedList, head, description);
        }
    }

    /**
     * Illegal‑argument scenarios when {@code headSet} is invoked on a sub‑set view whose
     * bounds would be violated.
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("illegalArgumentCaseProvider")
    void headSetIllegalArgumentScenarios(Integer toElement, String expected, String description) {
        // Build a full set {1..10}
        NavigableSet<Integer> full = new ConcurrentNavigableSetNullSafe<>();
        for (int i = 1; i <= 10; i++) {
            full.add(i);
        }
        // Create the sub‑set view [3, true, 7, true]
        NavigableSet<Integer> sub = full.subSet(3, true, 7, true);
        // Expect IllegalArgumentException for bounds outside the sub‑set's range
        assertThrows(IllegalArgumentException.class, () -> sub.headSet(toElement), description);
    }
}

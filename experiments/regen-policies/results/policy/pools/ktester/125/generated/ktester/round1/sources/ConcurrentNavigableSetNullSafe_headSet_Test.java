package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_headSet_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural‑order) constructor for each test case
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a deterministic ordering that includes a null element
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        set.clear();
    }

    /**
     * Populates the given set with the deterministic elements used in most tests.
     */
    private static void populateStandardElements(NavigableSet<String> s) {
        s.add("apple");
        s.add("banana");
        s.add("cherry");
        s.add("date");
    }

    /**
     * Returns a mutable list containing the elements of the provided set in iteration order.
     */
    private static List<String> asList(NavigableSet<String> s) {
        return new ArrayList<>(s);
    }

    private static Stream<Arguments> inclusiveTrueProvider() {
        return Stream.of(// Standard case – toElement present in the set
        Arguments.of("cherry", List.of("apple", "banana", "cherry"), "Standard case: non‑null toElement with inclusive = true."), // Null bound – maskNull makes the sentinel the lowest element, thus headSet is empty
        Arguments.of(null, Collections.emptyList(), "Null toElement with inclusive = true – expected empty set."), // toElement greater than any element – whole set should be returned
        Arguments.of("zebra", List.of("apple", "banana", "cherry", "date"), "toElement greater than any element – whole set expected."));
    }

    private static Stream<Arguments> inclusiveFalseProvider() {
        return Stream.of(// Standard case – toElement present, exclusive => elements before it
        Arguments.of("cherry", List.of("apple", "banana"), "Standard case: non‑null toElement with inclusive = false."), // Null bound – nothing is less than the sentinel
        Arguments.of(null, Collections.emptyList(), "Null toElement with inclusive = false – expected empty set."), // toElement smaller than any element – empty result
        Arguments.of("aardvark", Collections.emptyList(), "toElement smaller than the smallest element – empty set."), // toElement greater than any element – whole set (none equal)
        Arguments.of("zebra", List.of("apple", "banana", "cherry", "date"), "toElement greater than any element – whole set expected."));
    }

    private static Stream<Arguments> boundaryConditionsProvider() {
        return Stream.of(// First element inclusive
        Arguments.of("apple", true, List.of("apple"), "toElement equals the first element, inclusive = true."), // First element exclusive
        Arguments.of("apple", false, Collections.emptyList(), "toElement equals the first element, inclusive = false."), // Last element inclusive
        Arguments.of("date", true, List.of("apple", "banana", "cherry", "date"), "toElement equals the last element, inclusive = true."), // Last element exclusive
        Arguments.of("date", false, List.of("apple", "banana", "cherry"), "toElement equals the last element, inclusive = false."));
    }

    private static Stream<Arguments> customComparatorProvider() {
        return Stream.of(// inclusive = true, reverse order – suffix of natural order
        Arguments.of("banana", true, List.of("date", "cherry", "banana"), "Reverse‑order comparator, inclusive = true."), // inclusive = false, reverse order – elements strictly greater than toElement in natural order
        Arguments.of("banana", false, List.of("date", "cherry"), "Reverse‑order comparator, inclusive = false."));
    }

    private static Stream<Arguments> classCastExceptionProvider() {
        return Stream.of(Arguments.of(42, true, "ClassCastException when passing Integer as toElement."), Arguments.of(3.14, false, "ClassCastException when passing Double as toElement."), Arguments.of(Collections.singletonMap("customObject", "test"), true, "ClassCastException when passing a non‑Comparable custom object."));
    }

    private static Stream<Arguments> comparatorMismatchProvider() {
        return Stream.of(Arguments.of("apple", true, "Comparator expects Integer, but String provided – ClassCastException."), Arguments.of("banana", false, "Comparator expects Integer, but String provided – ClassCastException."));
    }

    @Test
    void testHeadSetExclusive() {
        // headSet(toElement, false) – elements strictly less than "banana"
        NavigableSet<String> head = set.headSet("banana", false);
        // Expected order: null, "apple"
        assertEquals(2, head.size(), "Exclusive headSet should contain two elements");
        assertTrue(head.contains(null), "Head set should contain null");
        assertTrue(head.contains("apple"), "Head set should contain \"apple\"");
        Iterator<String> it = head.iterator();
        assertNull(it.next(), "First element should be null");
        assertEquals("apple", it.next(), "Second element should be \"apple\"");
        assertFalse(it.hasNext(), "No more elements expected");
    }

    @Test
    void testHeadSetInclusive() {
        // headSet(toElement, true) – elements less than or equal to "banana"
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet("banana", true);
        assertEquals(3, head.size());
        assertTrue(head.contains(null));
        assertTrue(head.contains("apple"));
        assertTrue(head.contains("banana"));
        Iterator<String> it = head.iterator();
        assertNull(it.next());
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testHeadSetWithNullToElementInclusive() {
        // headSet(null, true) – should return a set that contains only the null sentinel
        NavigableSet<String> head = set.headSet(null, true);
        assertEquals(1, head.size(), "Head set with null bound inclusive should contain only null");
        assertTrue(head.contains(null));
        Iterator<String> it = head.iterator();
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testHeadSetWithNullToElementExclusive() {
        // headSet(null, false) – exclusive bound means empty set
        set.add(null);
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet(null, false);
        assertTrue(head.isEmpty(), "Exclusive head set with null bound should be empty");
    }

    @Test
    void testHeadSetOnEmptySet() {
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) empty).headSet("any", false);
        assertTrue(head.isEmpty(), "headSet on an empty set must be empty");
    }

    @ParameterizedTest(name = "[inclusive=true] toElement={0}")
    @MethodSource("inclusiveTrueProvider")
    void testHeadSet_InclusiveTrue(Object toElement, List<String> expected, String description) {
        // Arrange
        populateStandardElements((NavigableSet<String>) set);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet((String) toElement, true);
        // Assert
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[inclusive=false] toElement={0}")
    @MethodSource("inclusiveFalseProvider")
    void testHeadSet_InclusiveFalse(Object toElement, List<String> expected, String description) {
        // Arrange
        populateStandardElements((NavigableSet<String>) set);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet((String) toElement, false);
        // Assert
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[boundary] toElement={0}, inclusive={1}")
    @MethodSource("boundaryConditionsProvider")
    void testHeadSet_BoundaryConditions(String toElement, boolean inclusive, List<String> expected, String description) {
        // Arrange
        populateStandardElements((NavigableSet<String>) set);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) set).headSet(toElement, inclusive);
        // Assert
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[customComparator] toElement={0}, inclusive={1}")
    @MethodSource("customComparatorProvider")
    void testHeadSet_CustomComparator(String toElement, boolean inclusive, List<String> expected, String description) {
        // Arrange – reverse order comparator
        Comparator<String> reverse = Comparator.reverseOrder();
        NavigableSet<String> reverseSet = new ConcurrentNavigableSetNullSafe<>(reverse);
        populateStandardElements(reverseSet);
        // Act
        @SuppressWarnings("unchecked")
        NavigableSet<String> head = ((ConcurrentNavigableSetNullSafe<String>) reverseSet).headSet(toElement, inclusive);
        // Assert – order matters, so compare the list directly
        assertEquals(expected, asList(head), description);
    }

    @ParameterizedTest(name = "[classCast] toElement={0}")
    @MethodSource("classCastExceptionProvider")
    void testHeadSet_ExceptionClassCast(Object toElement, boolean inclusive, String description) {
        // Arrange – set contains only Strings
        populateStandardElements((NavigableSet<String>) set);
        // Act & Assert
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableSetNullSafe<String>) set).headSet((String) toElement, inclusive), description);
    }

    @ParameterizedTest(name = "[comparatorMismatch] toElement={0}")
    @MethodSource("comparatorMismatchProvider")
    void testHeadSet_ExceptionComparatorMismatch(String toElement, boolean inclusive, String description) {
        // Arrange – comparator that casts to Integer
        Comparator<Object> intComparator = (o1, o2) -> {
            // will throw ClassCastException for non‑Integer
            Integer i1 = (Integer) o1;
            Integer i2 = (Integer) o2;
            return i1.compareTo(i2);
        };
        NavigableSet<String> intSet = new ConcurrentNavigableSetNullSafe<>(intComparator);
        // Populate with Strings (the elements themselves are Strings)
        intSet.add("apple");
        intSet.add("banana");
        intSet.add("cherry");
        // Act & Assert
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableSetNullSafe<String>) intSet).headSet(toElement, inclusive), description);
    }
}

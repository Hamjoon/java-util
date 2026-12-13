package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_floor_Test {

    private NavigableSet<String> set;

    /**
     * Helper comparable class used for the second type‑mismatch scenario.
     */
    private static class MyComparable implements Comparable<MyComparable> {

        private final int value;

        MyComparable(int value) {
            this.value = value;
        }

        @Override
        public int compareTo(MyComparable o) {
            return Integer.compare(this.value, o.value);
        }

        @Override
        public String toString() {
            return "MyComparable{" + value + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default (natural ordering) constructor for most tests
        set = new ConcurrentNavigableSetNullSafe<>();
        // Populate with a known ordering
        set.add("apple");
        set.add("banana");
        set.add("cherry");
        // null is allowed
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid cross‑test contamination
        set.clear();
    }

    /**
     * Set used for the branch‑coverage group:
     * <ul>
     *   <li>contains a {@code null} sentinel</li>
     *   <li>contains two distinct non‑null elements: "banana" and "pear"</li>
     * </ul>
     */
    private static NavigableSet<String> createBranchCoverageSet() {
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>();
        s.add(null);
        s.add("banana");
        s.add("pear");
        return s;
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// floor(null) when null is stored – should return null
        Arguments.of(null, null, "null argument with stored null"), // floor(null) when null is NOT stored – we reuse the same set but remove null
        Arguments.of(null, null, "null argument without stored null"), // element present
        Arguments.of("banana", "banana", "present element"), // element absent but lower element exists
        Arguments.of("blueberry", "banana", "absent element with lower bound"), // element smaller than any stored element
        Arguments.of("aardvark", null, "no lower element"), // element greater than all stored elements
        Arguments.of("zucchini", "pear", "greater than max element"));
    }

    private static Stream<Arguments> additionalEdgeCasesProvider() {
        // Each argument supplies a pre‑configured set, the query element, the expected result and a description.
        return Stream.of(// Empty set – always null
        Arguments.of(new ConcurrentNavigableSetNullSafe<String>(), "any", null, "empty set"), // Set contains only null – any non‑null query should return null
        Arguments.of(singletonSetWithNull(), "apple", null, "only null element"), // Set contains null and "banana" – query "apple" (< "banana") should return null (masked null)
        Arguments.of(setWithNullAnd("banana"), "apple", null, "null + banana, query lower than banana"), // Set contains "pear" as highest element – query equal to highest returns itself
        Arguments.of(setWithElements("pear", "orange", "apple"), "pear", "pear", "highest element query"));
    }

    private static NavigableSet<String> singletonSetWithNull() {
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>();
        s.add(null);
        return s;
    }

    private static NavigableSet<String> setWithNullAnd(String... elems) {
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>();
        s.add(null);
        Collections.addAll(s, elems);
        return s;
    }

    private static NavigableSet<String> setWithElements(String... elems) {
        NavigableSet<String> s = new ConcurrentNavigableSetNullSafe<>();
        Collections.addAll(s, elems);
        return s;
    }

    @Test
    void floor_NaturalOrder_ElementPresent() {
        // floor of an element that exists should return the element itself
        assertEquals("banana", set.floor("banana"));
    }

    @Test
    void floor_NaturalOrder_ElementAbsent() {
        // floor of a value that is not present should return the greatest element less than it
        // "banana" < "blueberry" < "cherry"
        assertEquals("banana", set.floor("blueberry"));
    }

    @Test
    void floor_NaturalOrder_NoLowerElement() {
        // When there is no element less than or equal to the argument, null is returned
        assertNull(set.floor("aardvark"));
    }

    @Test
    void floor_WithNullArgument() {
        // floor(null) should return the greatest element <= null, which is null itself
        assertNull(set.floor(null));
    }

    @Test
    void floor_WithComparator_AndNulls() {
        // Comparator that orders strings by length, treating null as length 0
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> lengthSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        // length 4
        lengthSet.add("kiwi");
        // length 5
        lengthSet.add("apple");
        // length 0
        lengthSet.add(null);
        // length 6
        lengthSet.add("banana");
        // floor of a string with length 5 should be "apple"
        // "peach" length 5
        assertEquals("apple", lengthSet.floor("peach"));
        // floor of a string with length 3 should be null (length 0)
        // "cat" length 3, next lower is null
        assertNull(lengthSet.floor("cat"));
        // floor of null should be null
        assertNull(lengthSet.floor(null));
    }

    @Test
    void floor_EmptySet_ReturnsNull() {
        NavigableSet<String> empty = new ConcurrentNavigableSetNullSafe<>();
        assertNull(empty.floor("any"));
        assertNull(empty.floor(null));
    }

    @ParameterizedTest(name = "floor({0}) ⇒ {1} – {2}")
    @MethodSource("branchCoverageProvider")
    void floor_BranchCoverage(String input, String expected, String description) {
        // Build a fresh set for each invocation to allow mutation (removing null for case 2)
        NavigableSet<String> testSet = createBranchCoverageSet();
        // For the second case we explicitly remove the stored null element.
        if ("null argument without stored null".equals(description)) {
            testSet.remove(null);
        }
        assertEquals(expected, testSet.floor(input), description);
    }

    @ParameterizedTest(name = "{3}: floor({1}) ⇒ {2}")
    @MethodSource("additionalEdgeCasesProvider")
    void floor_AdditionalEdgeCases(NavigableSet<String> testSet, String query, String expected, String description) {
        assertEquals(expected, testSet.floor(query), description);
    }

    @Test
    void floor_TypeMismatch_IntegerThrowsClassCastException() {
        // The set is typed to hold Strings. Supplying an Integer should trigger a ClassCastException.
        NavigableSet<String> stringSet = new ConcurrentNavigableSetNullSafe<>();
        stringSet.add("alpha");
        stringSet.add("beta");
        assertThrows(ClassCastException.class, () -> ((ConcurrentNavigableSetNullSafe) stringSet).floor(42), "Calling floor with an Integer on a String set must throw ClassCastException");
    }

    @Test
    void floor_TypeMismatch_IncompatibleObjectThrowsClassCastException() {
        // Build a set of MyComparable objects.
        @SuppressWarnings("unchecked")
        NavigableSet rawSet = new ConcurrentNavigableSetNullSafe<>();
        rawSet.add(new MyComparable(1));
        rawSet.add(new MyComparable(5));
        // Query with an object that does not implement Comparable (or is not mutually comparable).
        Object incompatible = new Object();
        assertThrows(ClassCastException.class, () -> rawSet.floor(incompatible), "Calling floor with an incompatible object should propagate ClassCastException");
    }
}
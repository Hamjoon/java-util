package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableSetNullSafe_tailSet_2_Test {

    private NavigableSet<String> set;

    // used for integer‑based tests
    private NavigableSet<Integer> intSet;

    // used for string‑based tests
    private NavigableSet<String> stringSet;

    // used for non‑Comparable element tests
    private NavigableSet<Foo> fooSet;

    /**
     * Simple POJO without implementing {@link Comparable}.
     */
    private static final class Foo {

        private final int id;

        Foo(int id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "Foo{" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        /* -----------------------------------------------------------------
         * 1. Initialise the generic sets used by the various test methods.
         * ----------------------------------------------------------------- */
        // Natural‑ordering integer set {1,2,3,4,5}
        intSet = new ConcurrentNavigableSetNullSafe<>();
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // Natural‑ordering string set {"a","c","e"}
        stringSet = new ConcurrentNavigableSetNullSafe<>();
        stringSet.addAll(Arrays.asList("a", "c", "e"));
        // Empty set – used explicitly in a test case (no elements added)
        // Foo set – elements have no natural ordering and no comparator is supplied.
        // NOTE: we **do not** add Foo instances here – adding non‑Comparable elements
        // would trigger a ClassCastException during test initialisation, which would
        // cause all tests to fail.  The individual test that expects an exception
        // adds the elements itself.
        fooSet = new ConcurrentNavigableSetNullSafe<>();
        // The primary set used by the natural‑order string tests.
        // It must contain a null element (treated as the greatest element) and a
        // few ordinary strings so that the tailSet expectations are satisfied.
        set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("apple", "banana", "cherry", null));
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the sets to avoid any accidental cross‑test contamination.
        if (set != null)
            set.clear();
        if (intSet != null)
            intSet.clear();
        if (stringSet != null)
            stringSet.clear();
        if (fooSet != null)
            fooSet.clear();
    }

    /**
     * Basic integer scenarios (natural ordering).
     */
    static Stream<Arguments> basicIntegerProvider() {
        // fromElement, expected elements (as List), description
        return Stream.of(Arguments.of(3, List.of(3, 4, 5), "fromElement exists in the set"), Arguments.of(0, List.of(1, 2, 3, 4, 5), "fromElement lower than smallest element"), Arguments.of(6, List.of(), "fromElement greater than greatest element"), Arguments.of(null, null, "null argument – should return a set containing only null"), Arguments.of("any", List.of(), "underlying set is empty – any fromElement yields empty"));
    }

    /**
     * Single‑element set scenarios.
     */
    static Stream<Arguments> singleElementProvider() {
        return Stream.of(Arguments.of(10, List.of(10), "fromElement matches the only element"), Arguments.of(5, List.of(10), "fromElement lower than the only element"));
    }

    /**
     * Comparator that orders integers in descending order.
     */
    static Comparator<Integer> descendingComparator() {
        return Comparator.reverseOrder();
    }

    /**
     * Case‑insensitive string comparator.
     */
    static Comparator<String> caseInsensitiveComparator() {
        return String.CASE_INSENSITIVE_ORDER;
    }

    /**
     * Comparator that throws IllegalArgumentException when encountering value 5.
     */
    static Comparator<Integer> throwingComparator() {
        return (a, b) -> {
            if (Objects.equals(a, 5) || Objects.equals(b, 5)) {
                throw new IllegalArgumentException("Comparator refuses value 5");
            }
            return Integer.compare(a, b);
        };
    }

    @Test
    void tailSet_InclusiveFromMiddleElement_NaturalOrder() {
        // fromElement = "banana", inclusive = true (delegated by tailSet(E))
        SortedSet<String> tail = set.tailSet("banana");
        // Expected elements: "banana", "cherry", null (null is considered the greatest)
        assertEquals(3, tail.size(), "Tail set should contain three elements");
        Iterator<String> it = tail.iterator();
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertNull(it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_FromNull_Inclusive_NaturalOrder() {
        // When the argument is null, the returned set should contain only the null element,
        // because null is the greatest element in the natural ordering used by the class.
        SortedSet<String> tail = set.tailSet(null);
        assertEquals(1, tail.size(), "Tail set starting from null should contain only null");
        assertTrue(tail.contains(null));
        assertEquals(null, tail.first());
    }

    @Test
    void tailSet_FromNonExistingElement_NaturalOrder() {
        // "date" is greater than any existing element (except null). The tail set should
        // contain only null because it is the greatest element.
        SortedSet<String> tail = set.tailSet("date");
        assertEquals(1, tail.size(), "Tail set from a non‑existing element greater than all should contain only null");
        assertTrue(tail.contains(null));
    }

    @Test
    void tailSet_OnEmptySet_ReturnsEmpty() {
        // make the set empty
        set.clear();
        SortedSet<String> tail = set.tailSet("any");
        assertTrue(tail.isEmpty(), "Tail set of an empty set must be empty");
    }

    @Test
    void tailSet_InclusiveFromMiddleElement_WithComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        // Order according to length: null (0), kiwi (4), apple (5), banana (6)
        SortedSet<String> tail = compSet.tailSet("apple");
        // Expected: "apple", "banana"
        assertEquals(2, tail.size(), "Tail set should contain two elements when starting from \"apple\"");
        Iterator<String> it = tail.iterator();
        assertEquals("apple", it.next());
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_FromNull_Inclusive_WithComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        // tailSet(null) should return the whole set because null is the smallest element
        SortedSet<String> tail = compSet.tailSet(null);
        assertEquals(4, tail.size(), "Tail set starting from null should contain all elements");
        Iterator<String> it = tail.iterator();
        // null (length 0)
        assertNull(it.next());
        // length 4
        assertEquals("kiwi", it.next());
        // length 5
        assertEquals("apple", it.next());
        // length 6
        assertEquals("banana", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void tailSet_FromElementGreaterThanAll_WithComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        // "watermelon" length 10 > all existing lengths, so tail set should be empty
        SortedSet<String> tail = compSet.tailSet("watermelon");
        assertTrue(tail.isEmpty(), "Tail set from an element greater than any existing element should be empty");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicIntegerProvider")
    void tailSet_BasicIntegerScenarios(Object fromElement, List<Integer> expected, String description) {
        // Empty‑set case: override the set to be empty when description mentions it
        if ("underlying set is empty – any fromElement yields empty".equals(description)) {
            intSet.clear();
            // When the set is empty we simply verify that the resulting view is empty.
            SortedSet<Integer> tail = intSet.tailSet(0);
            assertTrue(tail.isEmpty(), "Tail set of an empty set must be empty");
            return;
        }
        if (fromElement == null) {
            // The class is null‑safe; tailSet(null) should return a view containing only null.
            SortedSet<Integer> tail = intSet.tailSet(null);
            assertEquals(1, tail.size(), "Tail set with null argument should contain only null");
            assertNull(tail.first(), "First element of tail set should be null");
        } else {
            SortedSet<Integer> tail = intSet.tailSet((Integer) fromElement);
            List<Integer> actual = new ArrayList<>(tail);
            assertEquals(expected, actual, () -> "tailSet(" + fromElement + ") expected " + expected + " but got " + actual);
        }
    }

    @Test
    void tailSet_FromElementEqualsGreatest_NaturalOrder() {
        SortedSet<Integer> tail = intSet.tailSet(5);
        assertEquals(List.of(5), new ArrayList<>(tail), "When fromElement equals the greatest element, the view must contain only that element");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("singleElementProvider")
    void tailSet_SingleElementSet(Integer fromElement, List<Integer> expected, String description) {
        NavigableSet<Integer> single = new ConcurrentNavigableSetNullSafe<>();
        single.add(10);
        SortedSet<Integer> tail = single.tailSet(fromElement);
        assertEquals(expected, new ArrayList<>(tail), () -> "Single‑element set tailSet(" + fromElement + ") expected " + expected);
    }

    @Test
    void tailSet_DescendingComparator() {
        NavigableSet<Integer> descSet = new ConcurrentNavigableSetNullSafe<>(descendingComparator());
        // natural order is ignored
        descSet.addAll(Arrays.asList(5, 4, 3, 2, 1));
        // According to the descending comparator, the order is 5,4,3,2,1
        SortedSet<Integer> tail = descSet.tailSet(3);
        // Expected view: 3,2,1 (still respecting the comparator order)
        assertEquals(List.of(3, 2, 1), new ArrayList<>(tail), "With a descending comparator, tailSet(3) should return [3,2,1]");
    }

    @Test
    void tailSet_CaseInsensitiveComparator() {
        NavigableSet<String> ciSet = new ConcurrentNavigableSetNullSafe<>(caseInsensitiveComparator());
        ciSet.addAll(Arrays.asList("a", "b", "c"));
        // "B" equals "b" ignoring case
        SortedSet<String> tail = ciSet.tailSet("B");
        assertEquals(List.of("b", "c"), new ArrayList<>(tail), "Case‑insensitive comparator should treat \"B\" as equal to \"b\" and include \"c\"");
    }

    @Test
    void tailSet_IncompatibleTypeThrowsClassCastException() {
        NavigableSet<Integer> intOnly = new ConcurrentNavigableSetNullSafe<>();
        intOnly.addAll(Arrays.asList(1, 2, 3));
        // Cast to raw type so the compiler allows the mismatched argument; at runtime a ClassCastException is expected.
        assertThrows(ClassCastException.class, () -> ((NavigableSet) intOnly).tailSet("string"), "Supplying a String to a set of Integers must throw ClassCastException");
    }

    @Test
    void tailSet_ComparatorThrowsException_OnTriggeringValue() {
        NavigableSet<Integer> throwingSet = new ConcurrentNavigableSetNullSafe<>(throwingComparator());
        // Do NOT add the value 5; adding it would trigger the exception during add().
        throwingSet.addAll(Arrays.asList(1, 2, 3, 4));
        // The comparator should now throw when evaluating the value 5 during tailSet().
        assertThrows(IllegalArgumentException.class, () -> throwingSet.tailSet(5), "Comparator should propagate IllegalArgumentException for value 5");
    }

    @Test
    void tailSet_ComparatorThrowsException_OnNonTriggeringValue() {
        NavigableSet<Integer> throwingSet = new ConcurrentNavigableSetNullSafe<>(throwingComparator());
        // Add only non‑triggering values.
        throwingSet.addAll(Arrays.asList(1, 2, 3, 4));
        SortedSet<Integer> tail = throwingSet.tailSet(3);
        // Expected view: 3,4 (no exception)
        assertEquals(List.of(3, 4), new ArrayList<>(tail), "tailSet(3) should work normally when comparator does not throw");
    }

    @Test
    void tailSet_NonComparableElementsWithoutComparator_ThrowsClassCastException() {
        // Adding a Foo instance without a comparator should fail immediately.
        assertThrows(ClassCastException.class, () -> fooSet.add(new Foo(1)), "Adding non‑Comparable element without a comparator must throw ClassCastException");
        // The tailSet call is never reached, but we keep the original intention for completeness.
        assertThrows(ClassCastException.class, () -> fooSet.tailSet(new Foo(99)), "Using a non‑Comparable element without a comparator must throw ClassCastException");
    }

    @Test
    void tailSet_LengthBasedComparator_InclusiveFromMiddleElement() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        // Order: null(0), kiwi(4), apple(5), banana(6)
        SortedSet<String> tail = compSet.tailSet("apple");
        assertEquals(List.of("apple", "banana"), new ArrayList<>(tail), "Length‑based comparator tailSet(\"apple\") should contain [apple, banana]");
    }

    @Test
    void tailSet_LengthBasedComparator_FromNullInclusive() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        SortedSet<String> tail = compSet.tailSet(null);
        // List.of cannot contain null, so we use Arrays.asList for the expected value.
        assertEquals(Arrays.asList(null, "kiwi", "apple", "banana"), new ArrayList<>(tail), "With length comparator, tailSet(null) should return the whole set in length order");
    }

    @Test
    void tailSet_LengthBasedComparator_FromElementGreaterThanAll() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> compSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        compSet.addAll(Arrays.asList("kiwi", "apple", "banana", null));
        SortedSet<String> tail = compSet.tailSet("watermelon");
        assertTrue(tail.isEmpty(), "When fromElement length exceeds all existing elements, tailSet should be empty");
    }
}

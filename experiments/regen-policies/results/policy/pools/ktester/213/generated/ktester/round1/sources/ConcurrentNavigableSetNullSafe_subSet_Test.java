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
class ConcurrentNavigableSetNullSafe_subSet_Test {

    private NavigableSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test – the default tests use a small alphabetic set.
        set = new ConcurrentNavigableSetNullSafe<>();
        set.add("a");
        set.add("b");
        set.add("c");
        set.add("d");
        set.add("e");
        // null is allowed and will be masked internally
        set.add(null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the set is cleared so that lingering state does not affect other tests
        set.clear();
    }

    private static Stream<Arguments> validNonNullBoundsProvider() {
        return Stream.of(Arguments.of("Subset from \"b\" (inclusive) to \"d\" (exclusive) should contain only the elements that lie between them.", "b", true, "d", false, Arrays.asList("b", "c")), Arguments.of("Subset from \"b\" (exclusive) to \"d\" (inclusive) should start after \"b\" and include \"d\".", "b", false, "d", true, Arrays.asList("c", "d")), Arguments.of("When the lower and upper bounds are equal and both inclusive, the resulting set must contain that single element.", "c", true, "c", true, Collections.singletonList("c")), Arguments.of("When the lower and upper bounds are equal but both exclusive, the resulting set must be empty.", "c", false, "c", false, Collections.emptyList()));
    }

    private static Stream<Arguments> nullBoundsProvider() {
        return Stream.of(// null lower bound, inclusive upper bound "c"
        Arguments.of("A null lower bound (treated as the smallest possible value) together with an inclusive upper bound \"c\" should return the full prefix of the set, including the stored null element.", null, true, "c", true, Arrays.asList(null, "a", "b", "c")), // null upper bound with lower bound "c" – should throw IllegalArgumentException
        Arguments.of("A null upper bound is considered greater than any non‑null element; however the underlying ConcurrentSkipListSet throws IllegalArgumentException when the lower bound is greater than the upper bound. The test verifies that the method propagates this exception.", "c", true, null, true, IllegalArgumentException.class), // both bounds null – full set
        Arguments.of("Both bounds are null, which should map to the sentinel representing null on both sides, resulting in the full set (including the stored null element).", null, true, null, true, Arrays.asList(null, "a", "b", "c", "d", "e")));
    }

    private static Stream<Arguments> invalidRangeProvider() {
        return Stream.of(Arguments.of("When the lower bound is greater than the upper bound, the underlying NavigableSet throws IllegalArgumentException. The test confirms that the wrapper method does not swallow the exception.", "e", true, "a", true), Arguments.of("Even with mixed inclusivity flags, a lower bound that is strictly greater than the upper bound must cause an exception.", "d", false, "c", true));
    }

    private static Stream<Arguments> incompatibleTypeProvider() {
        return Stream.of(Arguments.of("The underlying set holds String elements. Passing an Integer as the lower bound should cause the internal ConcurrentSkipListSet to throw ClassCastException, which must propagate through subSet.", 1, true, "d", false), Arguments.of("The set contains Strings, but the upper bound is a Boolean. The call should fail with ClassCastException from the underlying set.", "b", true, true, true));
    }

    @Test
    void testSubSetInclusiveInclusiveWithNullUpperBound() {
        // Subset from "banana" (inclusive) to null (inclusive) should contain banana, cherry, null
        NavigableSet<String> sub = set.subSet("banana", true, null, true);
        assertEquals(3, sub.size(), "Subset should contain three elements");
        assertTrue(sub.contains("banana"));
        assertTrue(sub.contains("cherry"));
        assertTrue(sub.contains(null));
    }

    @Test
    void testSubSetInclusiveExclusive() {
        // Subset from "banana" (inclusive) to "cherry" (exclusive) should contain only "banana"
        NavigableSet<String> sub = set.subSet("banana", true, "cherry", false);
        assertEquals(1, sub.size(), "Subset should contain only the lower bound element");
        assertTrue(sub.contains("banana"));
        assertFalse(sub.contains("cherry"));
    }

    @Test
    void testSubSetExclusiveExclusive() {
        // Subset from "banana" (exclusive) to null (exclusive) should contain only "cherry"
        NavigableSet<String> sub = set.subSet("banana", false, null, false);
        assertEquals(1, sub.size(), "Subset should contain only the element strictly between bounds");
        assertTrue(sub.contains("cherry"));
        assertFalse(sub.contains("banana"));
        assertFalse(sub.contains(null));
    }

    @Test
    void testSubSetModificationReflectsOriginalSet() {
        // Obtain a mutable subset and add a new element through it
        NavigableSet<String> sub = set.subSet("banana", true, null, true);
        assertTrue(sub.add("date"));
        // The original set should now contain the newly added element
        assertTrue(set.contains("date"));
        // Size checks
        assertEquals(5, set.size(), "Original set should have grown by one element");
        assertEquals(4, sub.size(), "Subset size should reflect the added element");
    }

    @Test
    void testSubSetEmptyWhenLowerBoundGreaterThanUpperBound() {
        // From a value that is greater than any existing element to null should be empty
        NavigableSet<String> sub = set.subSet("zebra", true, null, true);
        assertTrue(sub.isEmpty(), "Subset should be empty when lower bound is beyond all elements");
    }

    @Test
    void testSubSetIteratesInCorrectOrder() {
        // Verify that iteration order of the subset respects the original ordering (including null)
        NavigableSet<String> sub = set.subSet("banana", true, null, true);
        Iterator<String> it = sub.iterator();
        assertEquals("banana", it.next());
        assertEquals("cherry", it.next());
        assertEquals(null, it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void testSubSetWithCustomComparator() {
        Comparator<String> lengthComparator = Comparator.comparingInt(s -> s == null ? 0 : s.length());
        NavigableSet<String> customSet = new ConcurrentNavigableSetNullSafe<>(lengthComparator);
        customSet.add("a");
        customSet.add("bb");
        customSet.add("ccc");
        // length 0
        customSet.add(null);
        // Subset from "bb" (inclusive) to null (exclusive) – based on length ordering
        NavigableSet<String> sub = customSet.subSet("bb", true, null, false);
        // Ordering by length: null(0), "a"(1), "bb"(2), "ccc"(3)
        // Subset should contain "bb" only because null is exclusive and has smaller length
        assertEquals(1, sub.size());
        assertTrue(sub.contains("bb"));
        assertFalse(sub.contains("ccc"));
        assertFalse(sub.contains(null));
    }

    /**
     * Group: Valid subsets with non‑null bounds **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validNonNullBoundsProvider")
    void testValidNonNullBounds(String description, String from, boolean fromInc, String to, boolean toInc, List<String> expected) {
        NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
        assertEquals(expected.size(), sub.size(), description);
        assertTrue(sub.containsAll(expected), description);
    }

    /**
     * Group: Null handling in bounds **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullBoundsProvider")
    void testNullBounds(String description, String from, boolean fromInc, String to, boolean toInc, Object expected) {
        if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class)) {
            // Expected exception case
            assertThrows((Class<? extends Throwable>) expected, () -> set.subSet(from, fromInc, to, toInc), description);
        } else {
            @SuppressWarnings("unchecked")
            List<String> expectedList = (List<String>) expected;
            NavigableSet<String> sub = set.subSet(from, fromInc, to, toInc);
            assertEquals(expectedList.size(), sub.size(), description);
            assertTrue(sub.containsAll(expectedList), description);
        }
    }

    /**
     * Group: Invalid range handling **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidRangeProvider")
    void testInvalidRange(String description, String from, boolean fromInc, String to, boolean toInc) {
        assertThrows(IllegalArgumentException.class, () -> set.subSet(from, fromInc, to, toInc), description);
    }

    /**
     * Group: Returned set type and mutability **
     */
    @Test
    void testReturnedSetTypeAndMutability() {
        // Verify that the returned subset is a ConcurrentNavigableSetNullSafe and is mutable.
        NavigableSet<String> sub = set.subSet("b", true, "d", true);
        assertTrue(sub instanceof ConcurrentNavigableSetNullSafe, "Returned subset must be an instance of ConcurrentNavigableSetNullSafe");
        assertEquals(Arrays.asList("b", "c", "d"), new ArrayList<>(sub), "Subset should contain b, c, d in order");
        // Mutate the subset and ensure the original set reflects the change.
        assertTrue(sub.add("f"));
        assertTrue(set.contains("f"));
        assertTrue(sub.contains("f"));
    }

    /**
     * Group: Incompatible element type **
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("incompatibleTypeProvider")
    void testIncompatibleElementType(String description, Object from, boolean fromInc, Object to, boolean toInc) {
        assertThrows(ClassCastException.class, () -> ((NavigableSet) set).subSet(from, fromInc, to, toInc), description);
    }

    /**
     * Group: Custom comparator exception propagation **
     */
    @Test
    void testCustomComparatorExceptionPropagation() {
        // Comparator that throws IllegalArgumentException for any comparison.
        Comparator<String> explodingComparator = (o1, o2) -> {
            throw new IllegalArgumentException("Comparator deliberately fails");
        };
        NavigableSet<String> explodingSet = new ConcurrentNavigableSetNullSafe<>(explodingComparator);
        explodingSet.add("a");
        explodingSet.add("b");
        // null is allowed
        explodingSet.add(null);
        // Calling subSet with a null lower bound triggers the comparator and should propagate the exception.
        assertThrows(IllegalArgumentException.class, () -> explodingSet.subSet(null, true, "b", true), "Comparator exception must be propagated by subSet");
    }
}

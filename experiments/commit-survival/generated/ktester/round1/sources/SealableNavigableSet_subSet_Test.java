package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_subSet_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a known ordering
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
        // The original test suite also adds a null element; it is not required for subSet tests
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        set = null;
        sealedState = false;
    }

    private static Stream<Arguments> provideValidRangeCases() {
        return Stream.of(Arguments.of(1, 5, "[1, 2, 3, 4]"), // from == to → empty because upper bound exclusive
        Arguments.of(3, 3, "[]"));
    }

    private static Stream<Arguments> provideBoundaryInclusivity() {
        return Stream.of(Arguments.of(2, 4, "[2, 3]"));
    }

    private static Stream<Arguments> provideNullArgumentCases() {
        return Stream.of(Arguments.of(null, 5, NullPointerException.class), Arguments.of(1, null, NullPointerException.class));
    }

    private static Stream<Arguments> provideOutOfRangeCases() {
        return Stream.of(Arguments.of(-5, 3, "[1, 2]"), Arguments.of(4, 100, "[4, 5, 6]"));
    }

    private static Stream<Arguments> provideStringSetCases() {
        return Stream.of(Arguments.of("banana", "date", "[banana, cherry]"), Arguments.of("banana", "banana", "[]"));
    }

    private static Stream<Arguments> provideSingleElementCases() {
        return Stream.of(Arguments.of(10, 20, "[10]"), Arguments.of(5, 10, "[]"));
    }

    private static Stream<Arguments> provideNonExistentBounds() {
        return Stream.of(// Both bounds exist (2 exists, 5 exclusive)
        Arguments.of(2, 5, "[2, 3, 4]"), // Bounds between actual elements (2.5, 4.5)
        Arguments.of(2.5, 4.5, "[3.0, 4.0]"));
    }

    /**
     * Verify the simple {@code subSet(E fromElement, E toElement)} method returns a view that
     * includes the lower bound (inclusive) and excludes the upper bound (exclusive). Adding
     * elements respecting those bounds succeeds, while out‑of‑range additions throw
     * {@link IllegalArgumentException}.
     */
    @Test
    void testSubSetSimpleBounds() {
        // fromElement = 10 (inclusive), toElement = 30 (exclusive)
        SortedSet<Integer> subset = set.subSet(10, 30);
        // The original set contains 10,20,30,40 → subset should contain 10 and 20
        assertEquals(2, subset.size(), "Subset should contain exactly two elements (10,20)");
        assertTrue(subset.contains(10));
        assertTrue(subset.contains(20));
        assertFalse(subset.contains(30));
        // Adding an element equal to the lower bound is allowed (duplicate, size unchanged)
        subset.add(10);
        assertEquals(2, subset.size(), "Adding a duplicate lower‑bound element must not change size");
        // Adding a value inside the range succeeds
        subset.add(25);
        assertEquals(3, subset.size(), "Subset size should increase after adding 25");
        assertTrue(set.contains(25), "Parent set must reflect addition made through subset");
        // Adding the upper‑bound element must fail
        assertThrows(IllegalArgumentException.class, () -> subset.add(30), "Adding the exclusive upper‑bound element should throw IllegalArgumentException");
        // Adding a value below the lower bound must fail
        assertThrows(IllegalArgumentException.class, () -> subset.add(5), "Adding a value below the lower bound should throw IllegalArgumentException");
    }

    /**
     * When the backing {@link SealableNavigableSet} is sealed, any mutating operation on the
     * subset view must throw {@link UnsupportedOperationException}.
     */
    @Test
    void testSubSetModificationWhenSealed() {
        SortedSet<Integer> subset = set.subSet(10, 30);
        // Seal the backing set
        sealedState = true;
        // Mutating operations on the subset must be prohibited
        assertThrows(UnsupportedOperationException.class, () -> subset.add(25), "Adding to a subset while the set is sealed must throw UnsupportedOperationException");
        assertThrows(UnsupportedOperationException.class, subset::clear, "Clearing a subset while the set is sealed must throw UnsupportedOperationException");
    }

    /**
     * Verify that changes made through the subset view are reflected in the original set
     * and vice‑versa.
     */
    @Test
    void testSubsetReflectsParentChanges() {
        // should initially contain only 20
        SortedSet<Integer> subset = set.subSet(15, 35);
        assertEquals(1, subset.size());
        assertTrue(subset.contains(20));
        // Add via parent set – element falls inside subset range
        set.add(25);
        assertTrue(subset.contains(25), "Subset must see element added directly to parent set");
        // Remove via parent set – element disappears from subset
        set.remove(20);
        assertFalse(subset.contains(20), "Subset must reflect removal performed on parent set");
    }

    /**
     * Ensure that sealing after the subset view has been created still enforces immutability.
     */
    @Test
    void testSealAfterSubsetCreation() {
        SortedSet<Integer> subset = set.subSet(10, 30);
        // Subset is mutable at this point
        subset.add(25);
        assertTrue(set.contains(25));
        // Now seal the backing set
        sealedState = true;
        // Subsequent mutating attempts must fail
        assertThrows(UnsupportedOperationException.class, () -> subset.add(26));
        assertThrows(UnsupportedOperationException.class, subset::clear);
    }

    /**
     * Helper that converts a string representation like "[1, 2, 3]" into a List of
     * comparable elements of the appropriate type.
     */
    @SuppressWarnings("unchecked")
    private static <T> List<T> parseExpected(String expected, Class<T> clazz) {
        if (expected == null || expected.isEmpty() || expected.equals("[]")) {
            return Collections.emptyList();
        }
        // Remove surrounding brackets and split by comma
        String inner = expected.substring(1, expected.length() - 1).trim();
        String[] parts = inner.split("\\s*,\\s*");
        List<T> list = new ArrayList<>(parts.length);
        for (String p : parts) {
            if (clazz == Integer.class) {
                list.add((T) Integer.valueOf(p));
            } else if (clazz == String.class) {
                list.add((T) p);
            } else if (clazz == Double.class) {
                list.add((T) Double.valueOf(p));
            } else {
                throw new IllegalArgumentException("Unsupported type for parsing expected values");
            }
        }
        return list;
    }

    /**
     * 1. Valid subSet range & boundary inclusivity **
     */
    @ParameterizedTest(name = "{index} => from={0}, to={1}, expected={2}")
    @MethodSource("provideValidRangeCases")
    void testValidSubSetRange(Integer from, Integer to, String expected) {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        // Populate with 1..6
        for (int i = 1; i <= 6; i++) localSet.add(i);
        SortedSet<Integer> subset = localSet.subSet(from, to);
        List<Integer> expectedList = parseExpected(expected, Integer.class);
        assertEquals(expectedList, new ArrayList<>(subset), () -> "Expected subset " + expectedList + " but got " + subset);
    }

    /**
     * 2. Boundary inclusivity verification **
     */
    @ParameterizedTest(name = "Boundary incl: from={0}, to={1}, expected={2}")
    @MethodSource("provideBoundaryInclusivity")
    void testBoundaryInclusivity(Integer from, Integer to, String expected) {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        for (int i = 1; i <= 6; i++) localSet.add(i);
        SortedSet<Integer> subset = localSet.subSet(from, to);
        List<Integer> expectedList = parseExpected(expected, Integer.class);
        assertEquals(expectedList, new ArrayList<>(subset));
    }

    /**
     * 3. Empty original set **
     */
    @Test
    void testSubSetOnEmptySet() {
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(sealedSupplier);
        SortedSet<Integer> subset = emptySet.subSet(0, 10);
        assertTrue(subset.isEmpty(), "Subset of an empty set must be empty");
    }

    /**
     * 4. Invalid arguments – null values **
     */
    @ParameterizedTest(name = "Null argument: from={0}, to={1}")
    @MethodSource("provideNullArgumentCases")
    void testSubSetNullArguments(Integer from, Integer to, Class<? extends Throwable> expectedException) {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        localSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertThrows(expectedException, () -> localSet.subSet(from, to));
    }

    /**
     * 5. Invalid arguments – fromElement greater than toElement **
     */
    @Test
    void testSubSetFromGreaterThanTo() {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        localSet.addAll(Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8));
        assertThrows(IllegalArgumentException.class, () -> localSet.subSet(8, 3));
    }

    /**
     * 6. Range extending beyond set boundaries **
     */
    @ParameterizedTest(name = "Out‑of‑range: from={0}, to={1}, expected={2}")
    @MethodSource("provideOutOfRangeCases")
    void testOutOfRangeBounds(Integer from, Integer to, String expected) {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        for (int i = 1; i <= 6; i++) localSet.add(i);
        SortedSet<Integer> subset = localSet.subSet(from, to);
        List<Integer> expectedList = parseExpected(expected, Integer.class);
        assertEquals(expectedList, new ArrayList<>(subset));
    }

    /**
     * 7. String set ordering **
     */
    @ParameterizedTest(name = "String set: from=''{0}'', to=''{1}'', expected={2}")
    @MethodSource("provideStringSetCases")
    void testStringSetSubSet(String from, String to, String expected) {
        SealableNavigableSet<String> stringSet = new SealableNavigableSet<>(sealedSupplier);
        // Lexicographic order: apple, banana, cherry, date, elderberry
        stringSet.addAll(Arrays.asList("apple", "banana", "cherry", "date", "elderberry"));
        SortedSet<String> subset = stringSet.subSet(from, to);
        List<String> expectedList = parseExpected(expected, String.class);
        assertEquals(expectedList, new ArrayList<>(subset));
    }

    /**
     * 8. Single‑element set scenarios **
     */
    @ParameterizedTest(name = "Single‑element: from={0}, to={1}, expected={2}")
    @MethodSource("provideSingleElementCases")
    void testSingleElementSet(Integer from, Integer to, String expected) {
        SealableNavigableSet<Integer> singleSet = new SealableNavigableSet<>(sealedSupplier);
        singleSet.add(10);
        SortedSet<Integer> subset = singleSet.subSet(from, to);
        List<Integer> expectedList = parseExpected(expected, Integer.class);
        assertEquals(expectedList, new ArrayList<>(subset));
    }

    /**
     * 9. Modification reflection on subSet view **
     */
    @Test
    void testModificationReflectionOnSubsetView() {
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(sealedSupplier);
        localSet.addAll(Arrays.asList(1, 2, 3, 4, 5, 6));
        // should be [2,3,4]
        SortedSet<Integer> subset = localSet.subSet(2, 5);
        // Verify initial contents
        assertEquals(Arrays.asList(2, 3, 4), new ArrayList<>(subset));
        // Remove element 3 via subset view
        assertTrue(subset.remove(3), "Removal via subset should succeed");
        // Both views must reflect the removal
        assertEquals(Arrays.asList(2, 4), new ArrayList<>(subset));
        assertEquals(Arrays.asList(1, 2, 4, 5, 6), new ArrayList<>(localSet));
    }

    /**
     * 10. Non‑existent bounds within range **
     */
    @ParameterizedTest(name = "Non‑existent bounds: from={0}, to={1}, expected={2}")
    @MethodSource("provideNonExistentBounds")
    void testNonExistentBounds(Object from, Object to, String expected) {
        // Integer case
        if (from instanceof Integer && to instanceof Integer) {
            SealableNavigableSet<Integer> intSet = new SealableNavigableSet<>(sealedSupplier);
            intSet.addAll(Arrays.asList(1, 2, 3, 4, 5, 6));
            SortedSet<Integer> subset = intSet.subSet((Integer) from, (Integer) to);
            List<Integer> expectedList = parseExpected(expected, Integer.class);
            assertEquals(expectedList, new ArrayList<>(subset));
        } else if (from instanceof Double && to instanceof Double) {
            // Double case
            SealableNavigableSet<Double> dblSet = new SealableNavigableSet<>(sealedSupplier);
            dblSet.addAll(Arrays.asList(1.0, 2.0, 3.0, 4.0, 5.0, 6.0));
            SortedSet<Double> subset = dblSet.subSet((Double) from, (Double) to);
            List<Double> expectedList = parseExpected(expected, Double.class);
            assertEquals(expectedList, new ArrayList<>(subset));
        } else {
            fail("Unsupported type combination for non‑existent bounds test");
        }
    }

    /**
     * 11. Invalid arguments – incomparable types **
     */
    @Test
    void testIncomparableTypes() {
        // Set of Integers, but we pass Strings as bounds
        SealableNavigableSet<Integer> intSet = new SealableNavigableSet<>(sealedSupplier);
        intSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        assertThrows(ClassCastException.class, () -> intSet.subSet((Integer) (Object) "a", (Integer) (Object) "z"));
        // Mixed types (Integer from, String to)
        assertThrows(ClassCastException.class, () -> intSet.subSet(1, (Integer) (Object) "b"));
    }
}

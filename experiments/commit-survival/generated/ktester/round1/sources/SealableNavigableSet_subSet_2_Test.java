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
class SealableNavigableSet_subSet_2_Test {

    /**
     * The set under test.
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Mutable flag that the {@code sealedSupplier} reads.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier used by {@link SealableNavigableSet} to decide whether it is sealed.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    // -----------------------------------------------------------------
    static class Uncomparable {

        final int value;

        Uncomparable(int v) {
            this.value = v;
        }

        @Override
        public String toString() {
            return "U" + value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with a known ordering.
        set = new SealableNavigableSet<>(sealedSupplier);
        // allow null – the original test suite does this.
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        set = null;
        sealedState = false;
    }

    // -----------------------------------------------------------------
    private static SealableNavigableSet<Integer> intSet(Integer... elements) {
        // always unsealed for these tests
        Supplier<Boolean> supplier = () -> false;
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(supplier);
        for (Integer e : elements) {
            s.add(e);
        }
        return s;
    }

    private static <T> List<T> asList(NavigableSet<T> set) {
        return new ArrayList<>(set);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> validSubsetProvider() {
        return Stream.of(// from 2 (incl) to 5 (incl) → [2,3,4,5]
        Arguments.of(2, true, 5, true, List.of(2, 3, 4, 5)), // from 2 (excl) to 5 (excl) → [3,4]
        Arguments.of(2, false, 5, false, List.of(3, 4)), // from 2 (excl) to 5 (incl) → [3,4,5]
        Arguments.of(2, false, 5, true, List.of(3, 4, 5)), // from 2 (incl) to 5 (excl) → [2,3,4]
        Arguments.of(2, true, 5, false, List.of(2, 3, 4)));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> boundaryConditionProvider() {
        return Stream.of(// lower == upper, both inclusive → singleton set
        Arguments.of(3, true, 3, true, List.of(3)), // lower == upper, both exclusive → empty set
        Arguments.of(3, false, 3, false, List.of()));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// Null lower bound → NPE (TreeSet does not allow null)
        Arguments.of(null, true, 5, true, NullPointerException.class), // Null upper bound → NPE
        Arguments.of(2, true, null, true, NullPointerException.class), // from > to → IllegalArgumentException
        Arguments.of(5, true, 2, true, IllegalArgumentException.class), // Incompatible lower type → ClassCastException
        Arguments.of("string", true, 5, true, ClassCastException.class), // Incompatible upper type → ClassCastException
        Arguments.of(2, true, "string", true, ClassCastException.class));
    }

    @Test
    void subSet_isModifiableWhenUnsealed() {
        // from 10 (inclusive) to 30 (inclusive) – should contain 10,20,30
        NavigableSet<Integer> sub = set.subSet(10, true, 30, true);
        assertEquals(3, sub.size());
        // Adding a value that lies inside the range succeeds.
        assertTrue(sub.add(25));
        assertTrue(sub.contains(25));
        assertEquals(4, sub.size());
        // parent reflects the change
        assertEquals(6, set.size());
        // Adding a value equal to the upper bound (30) is allowed because inclusive.
        assertTrue(sub.add(30));
        // Duplicate adds are ignored by Set semantics – size unchanged.
        assertEquals(4, sub.size());
        // Adding a value outside the range must throw IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> sub.add(31));
        assertThrows(IllegalArgumentException.class, () -> sub.add(5));
    }

    @Test
    void subSet_isReadOnlyWhenSealed() {
        NavigableSet<Integer> sub = set.subSet(10, true, 30, true);
        // seal the underlying set
        sealedState = true;
        // Traversal must still work.
        Iterator<Integer> it = sub.iterator();
        assertDoesNotThrow(it::next);
        // Any mutating operation must now fail.
        assertThrows(UnsupportedOperationException.class, () -> sub.add(25));
        assertThrows(UnsupportedOperationException.class, sub::clear);
        assertThrows(UnsupportedOperationException.class, () -> sub.remove(20));
    }

    @Test
    void subSet_respectsInclusiveFlags() {
        // fromInclusive = false, toInclusive = false
        NavigableSet<Integer> sub = set.subSet(10, false, 30, false);
        // Should contain only 20 (10 and 30 are excluded)
        assertEquals(1, sub.size());
        assertTrue(sub.contains(20));
        assertFalse(sub.contains(10));
        assertFalse(sub.contains(30));
        // Adding a value equal to the excluded bounds must fail.
        assertThrows(IllegalArgumentException.class, () -> sub.add(10));
        assertThrows(IllegalArgumentException.class, () -> sub.add(30));
        // Adding a value strictly inside the range succeeds.
        assertTrue(sub.add(25));
        assertTrue(sub.contains(25));
        assertEquals(2, sub.size());
    }

    @Test
    void subSet_modificationsReflectedInParentSet() {
        NavigableSet<Integer> sub = set.subSet(15, true, 35, true);
        // Initially contains 20 and 30
        assertEquals(2, sub.size());
        // Remove an element via the subset view.
        assertTrue(sub.remove(20));
        assertFalse(set.contains(20));
        assertEquals(4, set.size());
        // Add a new element via the subset view.
        assertTrue(sub.add(25));
        assertTrue(set.contains(25));
        assertEquals(5, set.size());
    }

    @Test
    void subSet_illegalArguments() {
        // fromElement greater than toElement should throw IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> set.subSet(30, true, 10, true));
        // Null bounds are allowed only if the underlying set permits nulls.
        // The test set contains a null, so a null lower bound is acceptable.
        NavigableSet<Integer> sub = set.subSet(null, true, 10, true);
        assertTrue(sub.contains(null));
        assertTrue(sub.contains(10));
        assertEquals(2, sub.size());
    }

    @ParameterizedTest(name = "[{index}] subSet({0}, {1}, {2}, {3}) → {4}")
    @MethodSource("validSubsetProvider")
    void subSet_validCreation(Integer from, boolean fromInc, Integer to, boolean toInc, List<Integer> expected) {
        // Build a set containing the numbers 1‑6 (enough to cover the bounds)
        SealableNavigableSet<Integer> localSet = intSet(1, 2, 3, 4, 5, 6);
        NavigableSet<Integer> sub = localSet.subSet(from, fromInc, to, toInc);
        assertEquals(expected, asList(sub), "Subset contents differ from expectation");
    }

    @ParameterizedTest(name = "[{index}] subSet({0}, {1}, {2}, {3}) → {4}")
    @MethodSource("boundaryConditionProvider")
    void subSet_boundaryConditions(Integer from, boolean fromInc, Integer to, boolean toInc, List<Integer> expected) {
        SealableNavigableSet<Integer> localSet = intSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> sub = localSet.subSet(from, fromInc, to, toInc);
        assertEquals(expected, asList(sub), "Boundary condition subset mismatch");
    }

    @ParameterizedTest(name = "[{index}] subSet({0}, {1}, {2}, {3}) throws {4}")
    @MethodSource("exceptionScenarioProvider")
    void subSet_exceptionScenarios(Object from, boolean fromInc, Object to, boolean toInc, Class<? extends Throwable> expectedException) {
        // Use a set that does NOT contain null and is based on a TreeSet
        Supplier<Boolean> supplier = () -> false;
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(supplier);
        localSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // The call site is typed to Object so we need an unchecked cast.
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> casted = (NavigableSet<Integer>) localSet;
        assertThrows(expectedException, () -> casted.subSet((Integer) from, fromInc, (Integer) to, toInc));
    }

    @Test
    void subSet_nonComparableElementsThrowsClassCastException() {
        Supplier<Boolean> supplier = () -> false;
        SealableNavigableSet<Uncomparable> set = new SealableNavigableSet<>(supplier);
        set.add(new Uncomparable(1));
        set.add(new Uncomparable(3));
        Uncomparable lower = new Uncomparable(1);
        Uncomparable upper = new Uncomparable(3);
        // The underlying NavigableSet cannot compare Uncomparable instances → CCE
        assertThrows(ClassCastException.class, () -> set.subSet(lower, true, upper, true));
    }
}

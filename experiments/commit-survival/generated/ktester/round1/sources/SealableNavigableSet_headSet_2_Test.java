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
class SealableNavigableSet_headSet_2_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for each test and populate it with known values.
        set = new SealableNavigableSet<>(sealedSupplier);
        // The underlying set is a NavigableSet, ordering is natural for Integer.
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
        set.add(50);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag and clear the reference.
        sealedState = false;
        set = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// inclusive = true → includes the bound
        Arguments.of(3, true, Arrays.asList(1, 2, 3)), // inclusive = false → excludes the bound
        Arguments.of(3, false, Arrays.asList(1, 2)));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// bound smaller than smallest element → empty set
        Arguments.of(0, true, Collections.emptyList()), // bound larger than greatest element, exclusive → whole set
        Arguments.of(6, false, Arrays.asList(1, 2, 3, 4, 5)));
    }

    /* --------------------------------------------------------------------- */
    private static void assertThrowsAnyOf(Runnable executable, Class<? extends Throwable>... expected) {
        boolean thrown = false;
        for (Class<? extends Throwable> exp : expected) {
            try {
                executable.run();
                // If no exception, continue to next expected type.
            } catch (Throwable actual) {
                if (exp.isInstance(actual)) {
                    thrown = true;
                    break;
                } else {
                    // Unexpected exception type – rethrow to fail the test.
                    throw actual;
                }
            }
        }
        if (!thrown) {
            fail("Expected one of " + Arrays.toString(expected) + " to be thrown, but nothing was thrown.");
        }
    }

    @Test
    void headSetInclusiveTrue_containsUpperBound() {
        // toElement = 30, inclusive = true → should contain 30
        SortedSet<Integer> head = set.headSet(30, true);
        assertTrue(head.contains(30), "Inclusive headSet should contain the upper bound element");
        assertTrue(head.contains(20));
        assertTrue(head.contains(10));
        assertEquals(3, head.size());
        // Adding a new element within the range should be reflected in both sets.
        head.add(25);
        assertTrue(set.contains(25));
        assertEquals(6, set.size());
        assertEquals(4, head.size());
    }

    @Test
    void headSetInclusiveFalse_excludesUpperBound() {
        // toElement = 30, inclusive = false → should NOT contain 30
        SortedSet<Integer> head = set.headSet(30, false);
        assertFalse(head.contains(30), "Exclusive headSet should not contain the upper bound element");
        assertTrue(head.contains(20));
        assertTrue(head.contains(10));
        assertEquals(2, head.size());
        // Adding an element equal to the upper bound must fail.
        assertThrows(IllegalArgumentException.class, () -> head.add(30));
        // Adding a valid element works.
        head.add(25);
        assertTrue(set.contains(25));
        assertEquals(6, set.size());
        assertEquals(3, head.size());
    }

    @Test
    void headSetModificationWhenSealedThrows() {
        // Obtain a view, then seal the underlying set.
        SortedSet<Integer> head = set.headSet(40, false);
        // simulate sealing
        sealedState = true;
        // Reading is still allowed.
        assertDoesNotThrow(() -> head.contains(20));
        // Mutating through the view must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> head.add(15));
        assertThrows(UnsupportedOperationException.class, head::clear);
    }

    @Test
    void headSetReflectsChangesFromOriginalSet() {
        SortedSet<Integer> head = set.headSet(30, true);
        // Remove an element directly from the original set.
        assertTrue(set.remove(20));
        assertFalse(head.contains(20));
        assertEquals(2, head.size());
        // Add an element through the original set that is within the headSet range.
        set.add(25);
        assertTrue(head.contains(25));
        assertEquals(3, head.size());
    }

    @Test
    void headSetIsSealableNavigableSetInstance() {
        SortedSet<Integer> head = set.headSet(30, true);
        assertTrue(head instanceof SealableNavigableSet, "headSet should return a SealableNavigableSet view");
    }

    /**
     * Basic functionality: inclusive true/false with a small underlying set.
     */
    @ParameterizedTest(name = "{index}: headSet({0}, {1}) => {2}")
    @MethodSource("basicFunctionalityProvider")
    void headSetBasicFunctionality(Integer toElement, boolean inclusive, List<Integer> expected) {
        // Build a fresh set containing 1..5
        SealableNavigableSet<Integer> smallSet = new SealableNavigableSet<>(sealedSupplier);
        smallSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        SortedSet<Integer> head = smallSet.headSet(toElement, inclusive);
        List<Integer> actual = new ArrayList<>(head);
        assertEquals(expected, actual, () -> String.format("headSet(%d, %b) should produce %s", toElement, inclusive, expected));
    }

    /**
     * Edge cases where the bound is outside the range of the underlying set.
     */
    @ParameterizedTest(name = "{index}: headSet({0}, {1}) edge case => {2}")
    @MethodSource("edgeCasesProvider")
    void headSetEdgeCases(Integer toElement, boolean inclusive, List<Integer> expected) {
        SealableNavigableSet<Integer> smallSet = new SealableNavigableSet<>(sealedSupplier);
        smallSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        SortedSet<Integer> head = smallSet.headSet(toElement, inclusive);
        List<Integer> actual = new ArrayList<>(head);
        assertEquals(expected, actual, () -> String.format("Edge case headSet(%d, %b) should produce %s", toElement, inclusive, expected));
    }

    /**
     * Empty underlying set should always yield an empty headSet view.
     */
    @Test
    void headSetWithEmptyUnderlyingSet() {
        // Create a SealableNavigableSet with no elements.
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(sealedSupplier);
        SortedSet<Integer> head = emptySet.headSet(10, true);
        assertTrue(head.isEmpty(), "headSet on an empty underlying set must be empty");
        // Mutating the view should throw UnsupportedOperationException because the set is empty and sealed state is false.
        assertThrows(UnsupportedOperationException.class, () -> head.add(1));
    }

    /**
     * Passing a null element to headSet should result in NullPointerException
     * (mirroring the behaviour of TreeSet).
     */
    @Test
    void headSetWithNullElementThrowsNPE() {
        // The underlying set is a TreeSet (natural ordering) which does not allow nulls.
        assertThrows(NullPointerException.class, () -> set.headSet(null, true));
    }

    /**
     * Verify that modifications performed on the view are reflected in the original set.
     */
    @Test
    void headSetViewReflectsModifications() {
        // Underlying set {1,2,3,4,5}
        SealableNavigableSet<Integer> smallSet = new SealableNavigableSet<>(sealedSupplier);
        smallSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // view {1,2,3}
        SortedSet<Integer> head = smallSet.headSet(4, false);
        assertTrue(head.remove(2), "Removing through the view should succeed");
        // Underlying set must now be {1,3,4,5}
        List<Integer> expectedUnderlying = Arrays.asList(1, 3, 4, 5);
        assertEquals(expectedUnderlying, new ArrayList<>(smallSet), "Underlying set should reflect removal performed via headSet view");
    }

    /**
     * When the sealedSupplier reports a sealed state, any mutating operation on the view
     * must throw IllegalStateException (or UnsupportedOperationException depending on impl).
     */
    @Test
    void headSetSealedBehaviorThrowsOnMutation() {
        // Obtain a view before sealing.
        SortedSet<Integer> head = set.headSet(30, true);
        // Seal the underlying set.
        sealedState = true;
        // Adding via the view should fail with IllegalStateException (or UnsupportedOperationException).
        // The implementation under test throws UnsupportedOperationException, so we accept either.
        assertThrowsAnyOf(() -> head.add(31), IllegalStateException.class, UnsupportedOperationException.class);
        // Clearing the view should also fail.
        assertThrowsAnyOf(head::clear, IllegalStateException.class, UnsupportedOperationException.class);
    }

    /**
     * Passing an element of an incompatible type should propagate the ClassCastException
     * from the underlying NavigableSet (e.g., TreeSet).
     */
    @Test
    void headSetWithIncompatibleElementTypeThrowsClassCastException() {
        // The underlying set contains Integers; passing a String should fail.
        assertThrows(ClassCastException.class, () -> set.headSet((Integer) (Object) "string", true));
    }
}

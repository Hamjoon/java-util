package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_tailSet_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh set for every test and populate it with known values
        set = new SealableNavigableSet<>(sealedSupplier);
        // The original test suite adds a null element; we keep the same data set
        set.add(null);
        set.add(10);
        set.add(20);
        set.add(30);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset sealed flag so each test starts with an unsealed set
        sealedState = false;
    }

    /**
     * Helper to create a set with the supplied elements (no nulls).
     */
    private static SealableNavigableSet<Integer> createSet(Integer... elements) {
        Supplier<Boolean> alwaysUnsealed = () -> false;
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(alwaysUnsealed);
        for (Integer e : elements) {
            s.add(e);
        }
        return s;
    }

    /**
     * Data provider for the “basic functionality” group.
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(
                Arguments.of(3, List.of(4, 5), "tailSet(E) returns a live view starting at the given element when the element exists"),
                Arguments.of(2, List.of(3, 4, 5), "view starts at the smallest element greater than the supplied one"),
                Arguments.of(0, List.of(1, 2, 3, 4, 5), "full set is returned when fromElement is less than the smallest element"),
                Arguments.of(10, List.of(), "empty view when fromElement is greater than the greatest element")
        );
    }

    /**
     * Edge‑value scenarios (smallest and greatest element).
     */
    private static Stream<Arguments> edgeValuesProvider() {
        return Stream.of(
                Arguments.of(1, List.of(1, 2, 3, 4, 5), "fromElement equals the smallest element – full set"),
                Arguments.of(5, List.of(), "fromElement equals the greatest element – empty because inclusive is false")
        );
    }

    @Test
    void tailSet_excludesFromElementWhenInclusiveIsFalse() {
        // tailSet(E) delegates to tailSet(E, false)
        SortedSet<Integer> tail = set.tailSet(20);
        assertTrue(tail instanceof NavigableSet, "tailSet should be a NavigableSet");
        // 20 itself must be excluded because inclusive = false
        assertFalse(tail.contains(20), "tailSet should not contain the fromElement when inclusive is false");
        // Elements greater than 20 must be present
        assertTrue(tail.contains(30), "tailSet should contain elements greater than fromElement");
        // Size should reflect only the elements > 20 (null is considered less than any non‑null)
        assertEquals(1, tail.size(), "tailSet size should be 1 (only the element 30)");
    }

    @Test
    void tailSet_allowsModificationWhenUnsealed() {
        SortedSet<Integer> tail = set.tailSet(20);
        // sealedState is false by default
        assertDoesNotThrow(() -> tail.add(40));
        assertTrue(tail.contains(40));
        assertTrue(set.contains(40), "Modification of the view must affect the underlying set");
        assertEquals(5, set.size(), "Underlying set size must reflect the added element");
    }

    @Test
    void tailSet_disallowsModificationWhenSealed() {
        SortedSet<Integer> tail = set.tailSet(20);
        // switch to sealed mode
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> tail.add(40));
        assertThrows(UnsupportedOperationException.class, tail::clear);
    }

    @Test
    void tailSet_reflectsChangesMadeToOriginalSet() {
        SortedSet<Integer> tail = set.tailSet(10);
        // add a new element directly to the original set that belongs to the tail view
        assertTrue(set.add(25));
        // the tail view must now contain the newly added element
        assertTrue(tail.contains(25), "Tail view should reflect additions to the backing set");
        // remove an element via the original set and ensure the view updates
        assertTrue(set.remove(30));
        assertFalse(tail.contains(30), "Tail view should reflect removals from the backing set");
    }

    @Test
    void tailSet_withNullFromElementBehavesConsistently() {
        // The underlying set contains a null element. Requesting a tailSet from null
        // should return a view that excludes the null (because inclusive is false) and
        // contains all non‑null elements.
        SortedSet<Integer> tail = set.tailSet(null);
        assertFalse(tail.contains(null), "Tail set should not contain the null fromElement when inclusive is false");
        assertTrue(tail.contains(10));
        assertTrue(tail.contains(20));
        assertTrue(tail.contains(30));
        assertEquals(3, tail.size());
    }

    @ParameterizedTest(name = "[{index}] fromElement={0} → expected={1}")
    @MethodSource("basicFunctionalityProvider")
    void tailSet_basicFunctionality(Integer fromElement, List<Integer> expected, String description) {
        // Arrange – a set containing 1‑5
        SealableNavigableSet<Integer> localSet = createSet(1, 2, 3, 4, 5);
        // Act
        SortedSet<Integer> tail = localSet.tailSet(fromElement);
        // Assert – the view must contain exactly the expected elements
        assertEquals(expected.size(), tail.size(),
                "Size mismatch for fromElement=" + fromElement + " – " + description);
        assertIterableEquals(expected, tail,
                "Content mismatch for fromElement=" + fromElement + " – " + description);
        // Verify liveness: adding a new element via the view reflects in the backing set
        if (!expected.isEmpty()) {
            int newElement = Collections.max(expected) + 1;
            assertDoesNotThrow(() -> tail.add(newElement), "Adding to the view should not throw");
            assertTrue(tail.contains(newElement), "View must contain the newly added element");
            assertTrue(localSet.contains(newElement), "Backing set must also contain the newly added element");
        }
    }

    @ParameterizedTest(name = "[{index}] edge fromElement={0}")
    @MethodSource("edgeValuesProvider")
    void tailSet_edgeValues(Integer fromElement, List<Integer> expected, String description) {
        SealableNavigableSet<Integer> localSet = createSet(1, 2, 3, 4, 5);
        SortedSet<Integer> tail = localSet.tailSet(fromElement);
        assertIterableEquals(expected, tail, description);
    }

    @Test
    void tailSet_nullFromElement_throwsNullPointerException() {
        // The default set already contains a null element, but the contract requires NPE.
        // Remove the null first to provoke the exception.
        set.remove(null);
        assertThrows(NullPointerException.class, () -> set.tailSet(null),
                "Calling tailSet(null) must throw NullPointerException according to NavigableSet contract");
    }

    @Test
    void tailSet_wrongType_throwsClassCastException() {
        SealableNavigableSet<Integer> localSet = createSet(1, 2, 3);
        // Use a raw type cast to bypass compile‑time generic checks; the method will
        // attempt to cast the argument at runtime and should throw ClassCastException.
        assertThrows(ClassCastException.class, () -> ((SealableNavigableSet) localSet).tailSet("a"));
    }

    @Test
    void tailSet_outOfBoundsOnBoundedView_throwsIllegalArgumentException() {
        // Create a bounded view [2,4] (inclusive) and then request a tailSet starting before 2
        SealableNavigableSet<Integer> base = createSet(1, 2, 3, 4, 5);
        NavigableSet<Integer> bounded = base.subSet(2, true, 4, true);
        assertThrows(IllegalArgumentException.class, () -> bounded.tailSet(1),
                "tailSet(1) on a view bounded at 2 must throw IllegalArgumentException");
    }

    @Test
    void tailSet_sealedView_disallowsMutations() {
        // Arrange – unsealed set with elements 1‑5
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(() -> false);
        localSet.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // Act – obtain view, then seal the underlying set
        SortedSet<Integer> tail = localSet.tailSet(3);
        // make the supplier report sealed
        sealedState = true;
        // Assert – any mutating operation on the view must fail
        assertThrows(UnsupportedOperationException.class, () -> tail.add(6));
        assertThrows(UnsupportedOperationException.class, tail::clear);
    }
}
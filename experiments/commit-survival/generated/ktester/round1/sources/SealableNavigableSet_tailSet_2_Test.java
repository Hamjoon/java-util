package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_tailSet_2_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // The default constructor used by the original test suite expects a
        // Supplier<Boolean> and creates an *empty* underlying NavigableSet.
        // Afterwards we populate it with a known ordering.
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
        set.add(50);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        set = null;
        sealedState = false;
    }

    /**
     * Helper to create a fresh set containing the integers 1‑5.
     */
    private SealableNavigableSet<Integer> freshSmallSet() {
        SealableNavigableSet<Integer> s = new SealableNavigableSet<>(sealedSupplier);
        s.addAll(Arrays.asList(1, 2, 3, 4, 5));
        return s;
    }

    /**
     * --------------------------------------------------------------------
     *  Functional behaviour: inclusive / exclusive, null handling,
     *  sealed‑state mutating operations, live‑view updates.
     * --------------------------------------------------------------------
     */
    static Stream<Arguments> functionalBehaviourProvider() {
        return Stream.of(// inclusive tailSet should contain the fromElement and all higher elements.
        Arguments.of(3, true, "[3, 4, 5]"), // exclusive tailSet should start after the fromElement.
        Arguments.of(3, false, "[4, 5]"), // fromElement smaller than the smallest element (inclusive) -> whole set.
        Arguments.of(0, true, "[1, 2, 3, 4, 5]"), // fromElement smaller than the smallest element (exclusive) -> whole set.
        Arguments.of(0, false, "[1, 2, 3, 4, 5]"), // fromElement greater than the greatest element (inclusive) -> empty.
        Arguments.of(10, true, "[]"), // fromElement greater than the greatest element (exclusive) -> empty.
        Arguments.of(10, false, "[]"));
    }

    @Test
    void tailSetInclusive_AllowsModificationWhenUnsealed() {
        // includes 30
        NavigableSet<Integer> tail = set.tailSet(30, true);
        assertTrue(tail.contains(30), "Inclusive tailSet should contain the fromElement");
        assertEquals(3, tail.size(), "Tail set from 30 inclusive should have 3 elements (30,40,50)");
        // Adding a new element within the tail range should succeed
        assertDoesNotThrow(() -> tail.add(35));
        assertTrue(tail.contains(35));
        assertEquals(4, tail.size());
        assertEquals(6, set.size(), "Original set should also reflect the added element");
    }

    @Test
    void tailSetExclusive_ExcludesFromElementWhenUnsealed() {
        // excludes 30
        NavigableSet<Integer> tail = set.tailSet(30, false);
        assertFalse(tail.contains(30), "Exclusive tailSet should not contain the fromElement");
        assertEquals(2, tail.size(), "Tail set from 30 exclusive should have 2 elements (40,50)");
        // Adding an element that would belong to the tail set
        assertDoesNotThrow(() -> tail.add(45));
        assertTrue(tail.contains(45));
        assertEquals(3, tail.size());
        assertEquals(6, set.size(), "Original set should also contain the newly added element");
    }

    @Test
    void tailSetModificationThrowsWhenSealed() {
        NavigableSet<Integer> tail = set.tailSet(20, true);
        // seal the underlying set
        sealedState = true;
        // Any mutating operation on the view must fail
        assertThrows(UnsupportedOperationException.class, () -> tail.add(60));
        assertThrows(UnsupportedOperationException.class, tail::clear);
        assertThrows(UnsupportedOperationException.class, () -> tail.remove(30));
    }

    @Test
    void tailSetReflectsChangesMadeDirectlyToUnderlyingSet() {
        NavigableSet<Integer> tail = set.tailSet(20, true);
        // Modify the underlying set directly
        assertDoesNotThrow(() -> set.add(25));
        assertTrue(tail.contains(25), "Tail view should see elements added directly to the backing set");
        assertEquals(5, tail.size(), "Tail set size should be updated after direct modification");
    }

    @Test
    void tailSetReturnsSealableNavigableSetInstance() {
        NavigableSet<Integer> tail = set.tailSet(10, false);
        assertTrue(tail instanceof SealableNavigableSet, "tailSet should return a SealableNavigableSet that enforces the sealed contract");
    }

    @ParameterizedTest(name = "tailSet({0}, inclusive={1}) => {2}")
    @MethodSource("functionalBehaviourProvider")
    void tailSetFunctionalBehaviour(int fromElement, boolean inclusive, String expectedString) {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        NavigableSet<Integer> tail = smallSet.tailSet(fromElement, inclusive);
        // Convert to a list for easy comparison
        List<Integer> actual = new ArrayList<>(tail);
        assertEquals(expectedString, actual.toString(), () -> "Unexpected tailSet contents for fromElement=" + fromElement + " inclusive=" + inclusive);
    }

    @Test
    void tailSetNullFromElementPropagatesNPE() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        assertThrows(NullPointerException.class, () -> smallSet.tailSet(null, true), "Passing null should result in NullPointerException from the underlying set");
    }

    @Test
    void tailSetWhenSealed_AddThrowsIllegalStateException() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        // Seal the set *before* obtaining the view
        sealedState = true;
        NavigableSet<Integer> tail = smallSet.tailSet(2, true);
        assertThrows(IllegalStateException.class, () -> tail.add(6), "When sealed, mutating operations on the tail view must throw IllegalStateException");
    }

    @Test
    void tailSetWhenSealed_RemoveThrowsIllegalStateException() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        sealedState = true;
        NavigableSet<Integer> tail = smallSet.tailSet(2, true);
        assertThrows(IllegalStateException.class, () -> tail.remove(3), "When sealed, remove operation must throw IllegalStateException");
    }

    @Test
    void tailSetLiveViewReflectsAdditionToUnderlyingSet() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        NavigableSet<Integer> tail = smallSet.tailSet(2, true);
        // Add via the original set
        assertDoesNotThrow(() -> smallSet.add(6));
        assertTrue(tail.contains(6), "Live view must see element added directly to the backing set");
        assertEquals("[2, 3, 4, 5, 6]", new ArrayList<>(tail).toString(), "Tail view should contain the newly added element at the correct position");
    }

    @Test
    void tailSetLiveViewReflectsRemovalFromUnderlyingSet() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        NavigableSet<Integer> tail = smallSet.tailSet(3, true);
        // Remove via the original set
        assertTrue(smallSet.remove(4));
        assertFalse(tail.contains(4), "Live view must no longer contain element removed from the backing set");
        assertEquals("[3, 5]", new ArrayList<>(tail).toString(), "Tail view should reflect removal correctly");
    }

    @Test
    void tailSetRemoveFromElementWhenUnsealedSucceeds() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        NavigableSet<Integer> tail = smallSet.tailSet(3, true);
        assertTrue(tail.remove(3), "Removing the fromElement from an unsealed tailSet should succeed");
        assertFalse(smallSet.contains(3), "Removal must be visible in the original set");
        assertEquals("[4, 5]", new ArrayList<>(tail).toString(), "Tail set should reflect the removal");
    }

    @Test
    void tailSetOnEmptyUnderlyingSetReturnsEmpty() {
        SealableNavigableSet<Integer> emptySet = new SealableNavigableSet<>(sealedSupplier);
        NavigableSet<Integer> tail = emptySet.tailSet(1, true);
        assertTrue(tail.isEmpty(), "Tail set of an empty backing set must be empty");
    }

    @Test
    void tailSetAfterClearingOriginalBecomesEmpty() {
        SealableNavigableSet<Integer> smallSet = freshSmallSet();
        NavigableSet<Integer> tail = smallSet.tailSet(2, true);
        smallSet.clear();
        assertTrue(tail.isEmpty(), "After clearing the backing set, the previously obtained tail view must be empty");
    }

    @Test
    void tailSetWithIncompatibleTypeThrowsClassCastException() {
        // The set holds Integers; passing a String should cause the underlying
        // TreeSet to throw ClassCastException.
        SealableNavigableSet<Integer> intSet = freshSmallSet();
        assertThrows(ClassCastException.class, () -> intSet.tailSet((Integer) (Object) "a", true), "Incompatible fromElement type must propagate ClassCastException");
    }

    @Test
    void tailSetWithNegativeFromElementAndRejectingComparatorThrowsIllegalArgumentException() {
        // Comparator that rejects negative numbers by throwing IllegalArgumentException.
        Comparator<Integer> rejectNegatives = (a, b) -> {
            if (a < 0 || b < 0) {
                throw new IllegalArgumentException("Negative numbers not allowed");
            }
            return Integer.compare(a, b);
        };
        // Build a backing TreeSet with the custom comparator.
        NavigableSet<Integer> backing = new TreeSet<>(rejectNegatives);
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));
        SealableNavigableSet<Integer> setWithCustomComparator = new SealableNavigableSet<>(backing, sealedSupplier);
        // The call to tailSet should trigger the comparator with the negative fromElement.
        assertThrows(IllegalArgumentException.class, () -> setWithCustomComparator.tailSet(-5, true), "TailSet with a fromElement rejected by the comparator must propagate IllegalArgumentException");
    }
}
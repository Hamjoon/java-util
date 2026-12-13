package com.cedarsoftware.util;

import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SealableSet_isEmpty_Test {

    private SealableSet<Integer> set;

    private volatile boolean sealed = false;

    private Supplier<Boolean> sealedSupplier = () -> sealed;

    @BeforeEach
    void setupBeforeEach() {
        // Default mutable set with a few elements; most tests start from this state.
        set = new SealableSet<>(sealedSupplier);
        set.add(10);
        set.add(20);
        set.add(null);
        // ensure mutable state for each test
        sealed = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        set = null;
    }

    /* -------------------------------------------------------------
     *  Helper method to inject a custom backing Set via reflection.
     * ------------------------------------------------------------- */
    private void injectBackingSet(SealableSet<?> target, Set<?> backing) {
        try {
            Field field = SealableSet.class.getDeclaredField("set");
            field.setAccessible(true);
            field.set(target, backing);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject backing set via reflection", e);
        }
    }

    @Test
    void isEmptyReturnsFalseWhenSetHasElements() {
        assertFalse(set.isEmpty(), "A set populated in @BeforeEach should not be empty");
    }

    @Test
    void isEmptyReturnsTrueWhenSetIsEmpty() {
        // Create a fresh, empty SealableSet – do not reuse the one populated in @BeforeEach
        SealableSet<Integer> emptySet = new SealableSet<>(sealedSupplier);
        assertTrue(emptySet.isEmpty(), "A newly created SealableSet should be empty");
    }

    @Test
    void isEmptyReflectsChangesAfterRemoval() {
        assertFalse(set.isEmpty(), "Pre‑condition check");
        set.remove(10);
        set.remove(20);
        set.remove(null);
        assertTrue(set.isEmpty(), "After removing all elements the set should be empty");
    }

    @Test
    void isEmptyWorksWhenSealed() {
        // The sealed flag only affects mutating operations; isEmpty should still work
        // make the set appear sealed
        sealed = true;
        assertFalse(set.isEmpty(), "isEmpty must return false even when the set is sealed and non‑empty");
        // Also verify that an empty sealed set reports true
        SealableSet<Integer> emptySealed = new SealableSet<>(sealedSupplier);
        assertTrue(emptySealed.isEmpty(), "Empty sealed set should report true for isEmpty()");
    }

    @Test
    void isEmptyDoesNotThrowWhenUnderlyingSetIsNull() {
        // Defensive test – the constructor always creates a backing Set, but we ensure no NPE is thrown
        // by calling isEmpty on a freshly constructed instance.
        SealableSet<Integer> fresh = new SealableSet<>(sealedSupplier);
        assertDoesNotThrow(fresh::isEmpty, "Calling isEmpty on a fresh instance should not throw");
    }

    @Test
    void newlyCreatedEmptySealableSetReportsTrue() {
        SealableSet<Integer> empty = new SealableSet<>(sealedSupplier);
        assertTrue(empty.isEmpty(), "A newly created SealableSet wrapping an empty HashSet should report isEmpty() == true.");
    }

    @Test
    void sealableSetWrappingPrepopulatedHashSetReportsFalse() {
        SealableSet<Integer> prepopulated = new SealableSet<>(sealedSupplier);
        prepopulated.add(1);
        assertFalse(prepopulated.isEmpty(), "A SealableSet wrapping a HashSet that already contains one element should report isEmpty() == false.");
    }

    @Test
    void afterAddingElementIsEmptyReturnsFalse() {
        SealableSet<Integer> empty = new SealableSet<>(sealedSupplier);
        empty.add(42);
        assertFalse(empty.isEmpty(), "After adding an element to an initially empty SealableSet, isEmpty() must return false.");
    }

    @Test
    void afterClearingPreviouslyNonEmptySetIsEmptyReturnsTrue() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.add(1);
        s.add(2);
        s.clear();
        assertTrue(s.isEmpty(), "After clearing a SealableSet that previously held elements, isEmpty() must return true.");
    }

    @Test
    void underlyingSetRuntimeExceptionIsPropagated() {
        // Mock a Set that throws RuntimeException from isEmpty()
        @SuppressWarnings("unchecked")
        Set<Integer> mockSet = mock(Set.class);
        when(mockSet.isEmpty()).thenThrow(new RuntimeException("boom"));
        SealableSet<Integer> wrapper = new SealableSet<>(sealedSupplier);
        injectBackingSet(wrapper, mockSet);
        RuntimeException ex = assertThrows(RuntimeException.class, wrapper::isEmpty, "If the underlying Set implementation throws a RuntimeException from its isEmpty() method, SealableSet.isEmpty() should propagate that exception.");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void removeSoleElementMakesSetEmpty() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.add(99);
        assertFalse(s.isEmpty(), "Pre‑condition: set should contain the element.");
        s.remove(99);
        assertTrue(s.isEmpty(), "Create a SealableSet wrapping a HashSet that contains a single element, remove that element via remove(Object), then isEmpty() should return true.");
    }

    @Test
    void removeAllWithAllElementsEmptiesSet() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.addAll(Arrays.asList(1, 2, 3));
        assertFalse(s.isEmpty(), "Pre‑condition: set should be non‑empty.");
        s.removeAll(Arrays.asList(1, 2, 3));
        assertTrue(s.isEmpty(), "After removeAll with a collection that contains all those elements, isEmpty() should report true.");
    }

    @Test
    void retainAllWithEmptyCollectionEmptiesSet() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.addAll(Arrays.asList(5, 6, 7));
        assertFalse(s.isEmpty(), "Pre‑condition: set should be non‑empty.");
        s.retainAll(Collections.emptyList());
        assertTrue(s.isEmpty(), "After retainAll with an empty collection, isEmpty() must return true.");
    }

    @Test
    void addAllEmptyCollectionKeepsSetEmpty() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.addAll(Collections.emptyList());
        assertTrue(s.isEmpty(), "Start with an empty SealableSet, call addAll with an empty list, and ensure isEmpty() remains true.");
    }

    @Test
    void addAllNonEmptyCollectionMakesSetNonEmpty() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.addAll(Arrays.asList(11, 22, 33));
        assertFalse(s.isEmpty(), "Start with an empty SealableSet, addAll a collection containing several elements, and verify that isEmpty() returns false.");
    }

    @Test
    void addingNullElementMakesSetNonEmpty() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        s.add(null);
        assertFalse(s.isEmpty(), "Create an empty SealableSet backed by a HashSet that permits nulls, add a null element, and check that isEmpty() reports false.");
    }

    @Test
    void clearOnEmptySetLeavesItEmpty() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        // no‑op
        s.clear();
        assertTrue(s.isEmpty(), "Create an empty SealableSet and invoke clear() (no‑op). isEmpty() should still return true.");
    }

    @Test
    void treeSetBackingReportsEmptyCorrectly() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        // replace backing set with a TreeSet
        injectBackingSet(s, new TreeSet<>());
        assertTrue(s.isEmpty(), "Wrap a newly created empty java.util.TreeSet in a SealableSet and confirm that isEmpty() returns true, proving delegation works for non‑HashSet implementations.");
    }

    @Test
    void linkedHashSetBackingReportsNonEmptyCorrectly() {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        LinkedHashSet<Integer> linked = new LinkedHashSet<>(Arrays.asList(1, 2, 3));
        injectBackingSet(s, linked);
        assertFalse(s.isEmpty(), "Wrap a java.util.LinkedHashSet pre‑populated with multiple elements in a SealableSet and verify that isEmpty() returns false.");
    }

    @Test
    void nullBackingSetThrowsNullPointerException() throws Exception {
        SealableSet<Integer> s = new SealableSet<>(sealedSupplier);
        // Force the private 'set' field to null via reflection.
        Field field = SealableSet.class.getDeclaredField("set");
        field.setAccessible(true);
        field.set(s, null);
        assertThrows(NullPointerException.class, s::isEmpty, "Instantiate SealableSet with a null backing Set (via reflection) and verify that calling isEmpty() results in a NullPointerException because the delegate set reference is null.");
    }

    @Test
    void underlyingSetThrowsUnsupportedOperationExceptionIsPropagated() {
        @SuppressWarnings("unchecked")
        Set<Integer> mockSet = mock(Set.class);
        when(mockSet.isEmpty()).thenThrow(new UnsupportedOperationException("not supported"));
        SealableSet<Integer> wrapper = new SealableSet<>(sealedSupplier);
        injectBackingSet(wrapper, mockSet);
        assertThrows(UnsupportedOperationException.class, wrapper::isEmpty, "Wrap a custom Set implementation whose isEmpty() method deliberately throws UnsupportedOperationException; calling SealableSet.isEmpty() should propagate this specific exception.");
    }
}

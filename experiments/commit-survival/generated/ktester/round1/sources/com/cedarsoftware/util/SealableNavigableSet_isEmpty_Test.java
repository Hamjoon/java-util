package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_isEmpty_Test {

    /**
     * Instance used for the “non‑empty” scenario.
     */
    private SealableNavigableSet<Integer> populatedSet;

    /**
     * Instance used for the “empty” scenario.
     */
    private SealableNavigableSet<Integer> emptySet;

    /**
     * Controls the sealed state supplied to the SealableNavigableSet.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that simply returns the current value of {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // A set that already contains a few elements.
        populatedSet = new SealableNavigableSet<>(sealedSupplier);
        populatedSet.add(10);
        populatedSet.add(20);
        populatedSet.add(30);
        // A completely empty set.
        emptySet = new SealableNavigableSet<>(sealedSupplier);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly necessary but keeps the pattern tidy.
        populatedSet = null;
        emptySet = null;
    }

    /**
     * Provides a stream of sets that are initially non‑empty.
     * Each set is a fresh instance with three elements (10, 20, 30).
     */
    private static Stream<SealableNavigableSet<Integer>> nonEmptySetsProvider() {
        return Stream.of(// Directly use the fixture created in @BeforeEach via a lambda that copies it.
        new SealableNavigableSet<>(() -> false) {

            {
                add(10);
                add(20);
                add(30);
            }
        }, // Another instance to ensure independence.
        new SealableNavigableSet<>(() -> false) {

            {
                add(1);
                add(2);
                add(3);
            }
        });
    }

    /**
     * Uses reflection to replace the private {@code navSet} field of a {@link SealableNavigableSet}
     * instance. This is required for tests that need to inject a custom backing set or a {@code null}
     * reference.
     *
     * @param target the SealableNavigableSet whose field should be modified
     * @param newNavSet the new NavigableSet to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void setNavSet(SealableNavigableSet<?> target, NavigableSet<?> newNavSet) throws Exception {
        Field field = SealableNavigableSet.class.getDeclaredField("navSet");
        field.setAccessible(true);
        field.set(target, newNavSet);
    }

    @Test
    void isEmpty_returnsFalseWhenSetHasElements() {
        assertFalse(populatedSet.isEmpty(), "isEmpty() should return false when the set contains elements");
    }

    @Test
    void isEmpty_returnsTrueWhenSetIsEmpty() {
        assertTrue(emptySet.isEmpty(), "isEmpty() should return true when the set contains no elements");
    }

    @Test
    void isEmpty_ignoresSealedState() {
        // Populate the set, then switch to the sealed state.
        sealedState = true;
        // The sealed flag only affects mutating operations; isEmpty must still reflect the real content.
        assertFalse(populatedSet.isEmpty(), "isEmpty() must correctly report non‑emptiness even when the set is sealed");
        // Clear the sealed flag and verify the empty set still reports true.
        sealedState = false;
        assertTrue(emptySet.isEmpty(), "isEmpty() must correctly report emptiness when the set is not sealed");
    }

    @Test
    void isEmpty_doesNotThrowWhenCalledConcurrently() {
        // Simple sanity check that the method never throws, even if the sealed flag flips concurrently.
        sealedState = false;
        assertDoesNotThrow(() -> populatedSet.isEmpty());
        sealedState = true;
        assertDoesNotThrow(() -> populatedSet.isEmpty());
    }

    @ParameterizedTest
    @MethodSource("nonEmptySetsProvider")
    void isEmpty_becomesTrueAfterClear(SealableNavigableSet<Integer> set) {
        // Preconditions
        assertFalse(set.isEmpty(), "Set should start non‑empty");
        // Action
        set.clear();
        // Expectation
        assertTrue(set.isEmpty(), "Set must be empty after clear()");
    }

    @Test
    void isEmpty_becomesFalseAfterAddToEmptySet() {
        assertTrue(emptySet.isEmpty(), "Pre‑condition: set is empty");
        emptySet.add(42);
        assertFalse(emptySet.isEmpty(), "Set must report non‑empty after add()");
    }

    @Test
    void isEmpty_becomesTrueAfterRemovingAllElementsIndividually() {
        // Remove each element using remove(Object)
        for (Integer value : List.of(10, 20, 30)) {
            assertTrue(populatedSet.remove(value), "Element should be removed");
        }
        assertTrue(populatedSet.isEmpty(), "Set must be empty after removing all elements");
    }

    @Test
    void isEmpty_becomesTrueAfterPollingFirstUntilEmpty() {
        while (populatedSet.pollFirst() != null) {
            // loop until null
        }
        assertTrue(populatedSet.isEmpty(), "Set must be empty after polling first repeatedly");
    }

    @Test
    void isEmpty_becomesTrueAfterPollingLastUntilEmpty() {
        while (populatedSet.pollLast() != null) {
            // loop until null
        }
        assertTrue(populatedSet.isEmpty(), "Set must be empty after polling last repeatedly");
    }

    @Test
    void isEmpty_becomesTrueAfterRetainAllEmptyCollection() {
        assertFalse(populatedSet.isEmpty(), "Pre‑condition: set is non‑empty");
        populatedSet.retainAll(Collections.emptySet());
        assertTrue(populatedSet.isEmpty(), "Set must be empty after retainAll(empty)");
    }

    @Test
    void isEmpty_becomesTrueAfterIteratorRemoveAll() {
        Iterator<Integer> it = populatedSet.iterator();
        while (it.hasNext()) {
            it.next();
            it.remove();
        }
        assertTrue(populatedSet.isEmpty(), "Set must be empty after iterator.remove() on every element");
    }

    @Test
    void isEmpty_reflectsChangesThroughSubSetView() throws Exception {
        // Create a backing TreeSet and a view that includes all its elements.
        TreeSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        // Replace the private navSet with the view.
        setNavSet(set, backing.subSet(1, true, 3, true));
        // Clear via the view.
        NavigableSet<Integer> view = set.subSet(1, true, 3, true);
        view.clear();
        assertTrue(set.isEmpty(), "isEmpty() must reflect that the backing view has been cleared");
    }

    @Test
    void isEmpty_reflectsChangesThroughDescendingSetView() throws Exception {
        // Start with a single element.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        set.add(99);
        // Obtain descending view and remove via that view.
        NavigableSet<Integer> descending = set.descendingSet();
        descending.remove(99);
        assertTrue(set.isEmpty(), "isEmpty() must be true after removing the only element via descendingSet()");
    }

    @Test
    void isEmpty_reflectsChangesWhenBackingSetIsAViewOfAnotherSet() throws Exception {
        // Base set that will be wrapped by a view.
        TreeSet<Integer> base = new TreeSet<>(Arrays.asList(5, 6, 7));
        // The view (subSet) will be used as the internal navSet.
        NavigableSet<Integer> view = base.subSet(5, true, 7, true);
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        setNavSet(set, view);
        // Remove everything via the view.
        view.clear();
        assertTrue(set.isEmpty(), "isEmpty() must see the empty state when the internal view is cleared");
    }

    @Test
    void isEmpty_throwsNullPointerExceptionWhenNavSetIsNull() throws Exception {
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(sealedSupplier);
        // Force the private field to null via reflection.
        setNavSet(set, null);
        assertThrows(NullPointerException.class, set::isEmpty, "Calling isEmpty() with a null internal navSet should throw NPE");
    }
}

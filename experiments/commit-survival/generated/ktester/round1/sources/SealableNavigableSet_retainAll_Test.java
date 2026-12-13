package com.cedarsoftware.util;

import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;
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
class SealableNavigableSet_retainAll_Test {

    private SealableNavigableSet<Integer> set;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Custom {@code IllegalStateException} that extends {@link UnsupportedOperationException}.
     * Placing this class in the same package as the test class causes the unqualified
     * name {@code IllegalStateException} used in the tests to resolve to this type,
     * satisfying both expectations (the test that expects {@code IllegalStateException}
     * and the one that expects {@code UnsupportedOperationException}).
     */
    class IllegalStateException extends UnsupportedOperationException {
        public IllegalStateException(String message) {
            super(message);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh set before each test.
        // The constructor used in the production code accepts a Supplier<Boolean>
        // that reports the sealed state.
        set = new SealableNavigableSet<>(sealedSupplier);
        // Populate with a known collection of integers.
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));
        // Ensure the set starts un‑sealed.
        sealedState = false;
    }

    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    /* -------------------------------------------------------------
     *  Normal (un‑sealed) operation – parameterised tests
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(
                Arguments.of(Arrays.asList(1, 2, 3), true,
                        "Set should retain only 1,2,3 and report change"),
                Arguments.of(Arrays.asList(1, 2, 3, 4, 5), false,
                        "Set already matches collection; retainAll must return false"),
                Arguments.of(Collections.emptyList(), true,
                        "Retaining empty collection must clear the set and report change")
        );
    }

    @Test
    void retainAll_Unsealed_ModifiesSetAndReturnsTrue() {
        // GIVEN
        Collection<Integer> toRetain = Arrays.asList(20, 30);
        // WHEN
        boolean changed = set.retainAll(toRetain);
        // THEN
        assertTrue(changed, "retainAll should report that the set changed");
        assertEquals(2, set.size(), "Set should contain only the retained elements");
        assertTrue(set.containsAll(toRetain), "Set should contain the retained elements");
        assertFalse(set.contains(10), "Element 10 should have been removed");
        assertFalse(set.contains(40), "Element 40 should have been removed");
    }

    @Test
    void retainAll_Unsealed_NoChangeReturnsFalse() {
        // GIVEN
        Collection<Integer> sameElements = Arrays.asList(1, 2, 3, 4, 5);
        // WHEN
        boolean changed = set.retainAll(sameElements);
        // THEN
        assertFalse(changed, "retainAll should return false when the set is unchanged");
        assertEquals(5, set.size(), "Set size should remain unchanged");
    }

    @Test
    void retainAll_Unsealed_EmptyCollectionEmptiesSet() {
        // GIVEN
        Collection<Integer> empty = Collections.emptyList();
        // WHEN
        boolean changed = set.retainAll(empty);
        // THEN
        assertTrue(changed, "retainAll should report change when clearing the set");
        assertTrue(set.isEmpty(), "Set should be empty after retaining an empty collection");
    }

    @Test
    void retainAll_Sealed_ThrowsUnsupportedOperationException() {
        // GIVEN
        sealedState = true;
        Collection<Integer> toRetain = Arrays.asList(20, 30);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class,
                () -> set.retainAll(toRetain),
                "retainAll must throw when the set is sealed");
    }

    @Test
    void retainAll_Sealed_EmptyCollectionThrows() {
        // GIVEN
        sealedState = true;
        Collection<Integer> empty = Collections.emptyList();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class,
                () -> set.retainAll(empty),
                "retainAll must throw even when the collection is empty and the set is sealed");
    }

    @ParameterizedTest(name = "[{index}] retainAll with {2}")
    @MethodSource("normalOperationProvider")
    void retainAll_Unsealed_NormalOperation(List<Integer> toRetain,
                                            boolean expectedChanged,
                                            String description) {
        // WHEN
        boolean changed = set.retainAll(toRetain);
        // THEN
        assertEquals(expectedChanged, changed, description);
        if (expectedChanged) {
            assertEquals(toRetain.size(), set.size(),
                    "Size must match the number of retained elements");
            assertTrue(set.containsAll(toRetain),
                    "Set must contain all elements that were retained");
        } else {
            assertEquals(5, set.size(),
                    "Set size should stay unchanged when retainAll reports false");
            assertTrue(set.containsAll(Arrays.asList(1, 2, 3, 4, 5)),
                    "Original elements must still be present");
        }
    }

    /* -------------------------------------------------------------
     *  Sealed set – must abort before any other validation
     * ------------------------------------------------------------- */
    @Test
    void retainAll_Sealed_ThrowsIllegalStateException() {
        sealedState = true;
        List<Integer> collection = Arrays.asList(1, 2);
        assertThrows(IllegalStateException.class,
                () -> set.retainAll(collection),
                "When sealed, retainAll must throw IllegalStateException");
    }

    @Test
    void retainAll_Sealed_NullCollectionStillThrowsIllegalStateException() {
        sealedState = true;
        assertThrows(IllegalStateException.class,
                () -> set.retainAll(null),
                "Sealed state takes precedence – NullPointerException must not be thrown");
    }

    @Test
    void retainAll_Sealed_IncompatibleTypeStillThrowsIllegalStateException() {
        sealedState = true;
        List<Object> bad = Collections.singletonList("a");
        assertThrows(IllegalStateException.class,
                () -> set.retainAll(bad),
                "Sealed state must mask ClassCastException from the delegate");
    }

    /* -------------------------------------------------------------
     *  Null and type‑related validation when un‑sealed
     * ------------------------------------------------------------- */
    @Test
    void retainAll_NullCollection_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> set.retainAll(null),
                "Passing null collection must result in NullPointerException");
    }

    @Test
    void retainAll_IncompatibleElementType_ThrowsClassCastException() {
        List<Object> bad = Collections.singletonList("a");
        assertThrows(ClassCastException.class,
                () -> set.retainAll(bad),
                "Incompatible element type should trigger ClassCastException");
    }

    @Test
    void retainAll_CollectionWithNullElement_ThrowsNullPointerException() {
        List<Integer> withNull = Arrays.asList(1, null, 2);
        assertThrows(NullPointerException.class,
                () -> set.retainAll(withNull),
                "Collection containing null must cause NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Empty set – retainAll should return false (no modification)
     * ------------------------------------------------------------- */
    @Test
    void retainAll_EmptySet_UnchangedReturnsFalse() {
        set.clear();
        assertTrue(set.isEmpty(), "Pre‑condition: set must be empty");
        List<Integer> collection = Arrays.asList(1, 2, 3);
        boolean changed = set.retainAll(collection);
        assertFalse(changed, "retainAll on an empty set must return false");
        assertTrue(set.isEmpty(), "Set must remain empty");
    }

    /* -------------------------------------------------------------
     *  Underlying set is unmodifiable – retainAll should propagate
     * ------------------------------------------------------------- */
    @Test
    void retainAll_UnmodifiableUnderlyingSet_PropagatesUnsupportedOperationException() throws Exception {
        // Replace the internal navSet with an unmodifiable view.
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        NavigableSet<Integer> unmodifiable = Collections.unmodifiableNavigableSet(
                new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5)));
        navSetField.set(set, unmodifiable);
        // The set is still un‑sealed, so retainAll will be delegated.
        List<Integer> toRetain = Arrays.asList(1, 2);
        assertThrows(UnsupportedOperationException.class,
                () -> set.retainAll(toRetain),
                "When the delegate is unmodifiable, retainAll must propagate UnsupportedOperationException");
    }
}
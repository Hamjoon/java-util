package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_addAll_Test {

    /**
     * The set under test.
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Backing mutable flag used by the supplier.
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier that reflects the current {@code sealedState}.
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the sealed flag before each test.
        sealedState = false;
        // Create a fresh set with a few initial elements (including a null to mirror existing tests).
        set = new SealableNavigableSet<>(sealedSupplier);
        set.add(null);
        set.add(10);
        set.add(20);
    }

    /**
     * Supplies the test data for the "not sealed" scenarios.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a description (used only for readability in the test name),</li>
     *   <li>the collection to add (may be {@code null}),</li>
     *   <li>the expected result – either {@code Boolean.TRUE/FALSE} or the exception class.</li>
     * </ul>
     */
    private static Stream<Arguments> notSealedProvider() {
        return Stream.of(// Adding a collection of new elements to an empty set.
        Arguments.of("empty set, new elements", // we will create an empty set inside the test
        Collections.emptyList(), Arrays.asList(1, 2, 3), true), // Adding an empty collection – no change.
        Arguments.of("non‑empty set, empty collection", Arrays.asList(null, 10, 20), Collections.emptyList(), false), // Adding elements that already exist – no change.
        Arguments.of("non‑empty set, all existing elements", Arrays.asList(null, 10, 20), Arrays.asList(10, 20, null), false), // Mixed existing and new elements – should return true.
        Arguments.of("non‑empty set, mixed elements", Arrays.asList(null, 10, 20), Arrays.asList(2, 3, 4), true), // Null collection – should throw NPE.
        Arguments.of("null collection", Arrays.asList(null, 10, 20), null, NullPointerException.class));
    }

    private static Stream<Arguments> sealedProvider() {
        return Stream.of(Arguments.of("sealed set, non‑empty collection", Arrays.asList(10, 20), IllegalStateException.class), Arguments.of("sealed set, empty collection", Collections.emptyList(), IllegalStateException.class));
    }

    @Test
    void addAllWhenUnsealedAddsNewElementsAndReturnsTrue() {
        // Given
        // 5 and 15 are new, 25 is new as well
        Collection<Integer> toAdd = Arrays.asList(5, 15, 25);
        // When
        boolean result = set.addAll(toAdd);
        // Then
        assertTrue(result, "addAll should return true when the set changes");
        assertEquals(6, set.size(), "Set size should reflect the newly added elements");
        assertTrue(set.containsAll(toAdd), "All new elements must be present in the set");
    }

    @Test
    void addAllWhenUnsealedAddsNullAndReturnsTrueIfNullWasAbsent() {
        // Given a set that already contains null, remove it first to test null addition.
        set.remove(null);
        assertFalse(set.contains(null));
        Collection<Integer> toAdd = Collections.singletonList(null);
        // When
        boolean result = set.addAll(toAdd);
        // Then
        assertTrue(result, "addAll should return true when null is added");
        assertTrue(set.contains(null), "Set must contain null after addition");
    }

    @Test
    void addAllWhenUnsealedWithOnlyExistingElementsReturnsFalse() {
        // Given a collection that only contains elements already present in the set.
        Collection<Integer> toAdd = Arrays.asList(10, 20, null);
        // When
        boolean result = set.addAll(toAdd);
        // Then
        assertFalse(result, "addAll should return false when no new elements are added");
        assertEquals(3, set.size(), "Set size must remain unchanged");
    }

    @Test
    void addAllWhenSealedThrowsUnsupportedOperationException() {
        // Given
        // seal the set
        sealedState = true;
        Collection<Integer> toAdd = Arrays.asList(30, 40);
        // When / Then
        assertThrows(UnsupportedOperationException.class, () -> set.addAll(toAdd), "addAll must throw when the set is sealed");
    }

    @Test
    void addAllWithNullCollectionThrowsNullPointerException() {
        // The contract of Collection.addAll states that a null argument results in NPE.
        assertThrows(NullPointerException.class, () -> set.addAll(null), "addAll should throw NullPointerException when the collection argument is null");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("notSealedProvider")
    void addAll_NotSealed_VariousScenarios(String description, List<Integer> initialElements, Collection<Integer> toAdd, Object expected) {
        // -----------------------------------------------------------------
        // Arrange – create a set that matches the required initial state.
        // -----------------------------------------------------------------
        SealableNavigableSet<Integer> localSet = new SealableNavigableSet<>(() -> false);
        if (initialElements != null) {
            initialElements.forEach(localSet::add);
        }
        int sizeBefore = localSet.size();
        // -----------------------------------------------------------------
        // Act & Assert
        // -----------------------------------------------------------------
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception.
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> localSet.addAll(toAdd), "addAll should throw " + exClass.getSimpleName() + " when " + description);
        } else {
            // Expected a boolean result.
            boolean result = localSet.addAll(toAdd);
            boolean expectedResult = (Boolean) expected;
            assertEquals(expectedResult, result, "addAll return value mismatch for scenario: " + description);
            // Verify size change semantics.
            if (toAdd == null) {
                // This branch is never reached because null case is handled above.
                return;
            }
            // Determine how many *new* elements the collection contributes.
            long distinctNew = toAdd.stream().filter(Objects::nonNull).filter(e -> !localSet.contains(e)).count();
            // Null is a valid element – count it separately.
            if (toAdd.contains(null) && !localSet.contains(null)) {
                distinctNew++;
            }
            int expectedSize = sizeBefore + (int) distinctNew;
            assertEquals(expectedSize, localSet.size(), "Set size after addAll does not match expectation for scenario: " + description);
            // All elements from the collection must be present after the call.
            assertTrue(localSet.containsAll(toAdd), "Set must contain all elements from the collection after addAll for scenario: " + description);
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("sealedProvider")
    void addAll_Sealed_ThrowsIllegalStateException(String description, Collection<Integer> toAdd, Class<? extends Throwable> expectedException) {
        // Seal the set created by @BeforeEach.
        sealedState = true;
        assertThrows(expectedException, () -> set.addAll(toAdd), "addAll must throw " + expectedException.getSimpleName() + " when the set is sealed (" + description + ")");
    }

    @Test
    void addAllWhenSealedThrowsIllegalStateException() {
        // Given
        // seal the set
        sealedState = true;
        Collection<Integer> toAdd = Arrays.asList(30, 40);
        // When / Then
        assertThrows(IllegalStateException.class, () -> set.addAll(toAdd), "addAll must throw IllegalStateException when the set is sealed");
    }
}

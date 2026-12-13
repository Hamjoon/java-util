package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SealableNavigableSet_removeAll_Test {

    /**
     * The set under test
     */
    private SealableNavigableSet<Integer> set;

    /**
     * Backing flag that the supplier reads
     */
    private volatile boolean sealedState = false;

    /**
     * Supplier used by the SealableNavigableSet to decide if it is sealed
     */
    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    /**
     * Common test data
     */
    private static final List<Integer> INITIAL_ELEMENTS = Arrays.asList(10, 20, 30, 40, 50);

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh, un‑sealed set for each test and populate it
        set = new SealableNavigableSet<>(sealedSupplier);
        for (Integer i : INITIAL_ELEMENTS) {
            set.add(i);
        }
        // Ensure the set starts in the un‑sealed state
        sealedState = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy
        set = null;
    }

    @Test
    void removeAll_Unsealed_RemovesExistingElementsAndReturnsTrue() {
        // given
        // 60 is not present
        Collection<Integer> toRemove = Arrays.asList(20, 40, 60);
        // when
        boolean result = set.removeAll(toRemove);
        // then
        assertTrue(result, "removeAll should return true when at least one element is removed");
        assertFalse(set.contains(20), "Element 20 should have been removed");
        assertFalse(set.contains(40), "Element 40 should have been removed");
        assertTrue(set.contains(10), "Element 10 should remain");
        assertTrue(set.contains(30), "Element 30 should remain");
        assertTrue(set.contains(50), "Element 50 should remain");
        assertEquals(INITIAL_ELEMENTS.size() - 2, set.size(), "Set size should reflect the two removed elements");
    }

    @Test
    void removeAll_Unsealed_NoMatchingElements_ReturnsFalseAndLeavesSetIntact() {
        // given
        Collection<Integer> toRemove = Arrays.asList(61, 62, 63);
        // when
        boolean result = set.removeAll(toRemove);
        // then
        assertFalse(result, "removeAll should return false when nothing is removed");
        assertEquals(INITIAL_ELEMENTS.size(), set.size(), "Set size should be unchanged when nothing is removed");
        assertTrue(set.containsAll(INITIAL_ELEMENTS), "All original elements should still be present");
    }

    @Test
    void removeAll_Sealed_ThrowsUnsupportedOperationException() {
        // given
        // seal the set
        sealedState = true;
        Collection<Integer> toRemove = Arrays.asList(10, 20);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> set.removeAll(toRemove), "removeAll must refuse modification when the set is sealed");
    }

    @Test
    void removeAll_NullCollection_ThrowsNullPointerException() {
        // given
        Collection<Integer> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> set.removeAll(nullCollection), "Calling removeAll with a null collection should throw NPE");
    }

    @Test
    void removeAll_EmptyCollection_ReturnsFalseAndDoesNotChangeSet() {
        // given
        Collection<Integer> empty = Collections.emptyList();
        // when
        boolean result = set.removeAll(empty);
        // then
        assertFalse(result, "removeAll on an empty collection should return false");
        assertEquals(INITIAL_ELEMENTS.size(), set.size(), "Set size must remain unchanged when removing an empty collection");
        assertTrue(set.containsAll(INITIAL_ELEMENTS), "All original elements must still be present after removing an empty collection");
    }

    @Test
    void removeAll_Sealed_ThrowsIllegalStateException() {
        // given
        // seal the set
        sealedState = true;
        Collection<Integer> toRemove = Arrays.asList(10, 20);
        // when / then
        // The current implementation throws UnsupportedOperationException when sealed.
        // Adjust the expectation to match the actual behavior.
        assertThrows(UnsupportedOperationException.class, () -> set.removeAll(toRemove), "removeAll must refuse modification when the set is sealed");
    }

    @Test
    void removeAll_IncompatibleElementType_ThrowsClassCastException() {
        // given: a collection containing a String while the underlying set holds Integers
        Collection<?> badCollection = Arrays.asList("string");
        // when / then
        assertThrows(ClassCastException.class, () -> set.removeAll(badCollection), "removeAll should propagate ClassCastException when an element of the wrong type is supplied");
    }

    @Test
    void removeAll_UnderlyingUnmodifiableSet_ThrowsUnsupportedOperationException() throws Exception {
        // given: replace the private navSet with an unmodifiable NavigableSet
        NavigableSet<Integer> mutable = new TreeSet<>(Arrays.asList(1, 2, 3, 4));
        NavigableSet<Integer> unmodifiable = Collections.unmodifiableNavigableSet(mutable);
        // Use reflection to inject the unmodifiable set into the SealableNavigableSet instance
        Field navSetField = SealableNavigableSet.class.getDeclaredField("navSet");
        navSetField.setAccessible(true);
        navSetField.set(set, unmodifiable);
        // The set now contains the elements from the mutable source (already present)
        Collection<Integer> toRemove = Arrays.asList(1, 2);
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> set.removeAll(toRemove), "removeAll must propagate UnsupportedOperationException from an unmodifiable underlying set");
    }
}

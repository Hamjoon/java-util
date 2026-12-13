package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CompactCILinkedSet_getNewSet_Test {

    /**
     * Instance used for the tests.
     */
    private CompactCILinkedSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor for a fresh instance before each test.
        set = new CompactCILinkedSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the set to avoid side‑effects if future tests are added.
        set.clear();
    }

    @Test
    void getNewSetReturnsNullOnFreshInstance() {
        // When called on a newly created set, the method should return null.
        Set<String> result = set.getNewSet();
        assertNull(result, "getNewSet() should return null for a fresh CompactCILinkedSet");
    }

    @Test
    void getNewSetReturnsNullAfterAddingElements() {
        // Populate the set with a few values.
        Collection<String> data = Arrays.asList("One", "Two", "Three");
        set.addAll(data);
        // The protected method should still return null regardless of the internal state.
        Set<String> result = set.getNewSet();
        assertNull(result, "getNewSet() should return null even after elements have been added");
    }

    @Test
    void getNewSetReturnsNullWhenConstructedFromCollection() {
        // Construct the set using the Collection‑based constructor.
        Collection<String> source = Arrays.asList("Alpha", "Beta");
        CompactCILinkedSet<String> fromCollection = new CompactCILinkedSet<>(source);
        // Verify the same contract holds.
        Set<String> result = fromCollection.getNewSet();
        assertNull(result, "getNewSet() should return null for a set created from a collection");
    }

    /**
     * Ensure that invoking a method on the returned {@code Set} without a null‑check
     * throws a {@link NullPointerException}, confirming the method truly returns {@code null}.
     */
    @Test
    void getNewSetReturnsNullCausesNPEWhenUsed() {
        Set<String> result = set.getNewSet();
        assertThrows(NullPointerException.class, () -> result.size(), "Calling a method on the null Set should throw NullPointerException");
    }

    /**
     * Verify that calling {@code getNewSet()} does not alter the internal state of the set.
     * The size and contents should remain unchanged before and after the call.
     */
    @Test
    void getNewSetHasNoSideEffectsOnInstanceState() {
        // Populate the set with known values.
        set.addAll(Arrays.asList("Apple", "Banana", "Cherry"));
        int sizeBefore = set.size();
        // Capture a snapshot of the elements.
        Set<String> snapshotBefore = Set.copyOf(set);
        // Call the method under test.
        Set<String> result = set.getNewSet();
        assertNull(result, "Expected getNewSet() to return null");
        // Verify size and contents are unchanged.
        assertEquals(sizeBefore, set.size(), "Size of CompactCILinkedSet should remain unchanged after getNewSet()");
        assertEquals(snapshotBefore, set, "Contents of CompactCILinkedSet should remain unchanged after getNewSet()");
    }
}

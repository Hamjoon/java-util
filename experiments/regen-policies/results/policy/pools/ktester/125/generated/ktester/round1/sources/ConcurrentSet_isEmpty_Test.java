package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentSet_isEmpty_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConcurrentSet<Integer> set;

    /**
     * Called before each test method – creates a clean, empty set.
     */
    @BeforeEach
    void setupBeforeEach() {
        set = new ConcurrentSet<>();
    }

    /**
     * Called after each test method – clears reference to help GC.
     */
    @AfterEach
    void teardownAfterEach() {
        set = null;
    }

    /**
     * Verify that a newly‑created set reports empty.
     */
    @Test
    void emptySet_isEmpty_returnsTrue() {
        assertTrue(set.isEmpty(), "A newly created set should be empty");
        assertEquals(0, set.size(), "Size of a newly created set should be 0");
    }

    /**
     * Verify that adding a single element makes the set non‑empty.
     */
    @Test
    void afterAdd_isEmpty_returnsFalse() {
        assertTrue(set.add(42), "Adding a new element should return true");
        assertFalse(set.isEmpty(), "Set should not be empty after adding an element");
        assertEquals(1, set.size(), "Size should be 1 after adding one element");
    }

    /**
     * Verify that removing the only element restores emptiness.
     */
    @Test
    void afterAddAndRemove_isEmpty_returnsTrue() {
        set.add(99);
        assertFalse(set.isEmpty(), "Set should not be empty after addition");
        assertTrue(set.remove(99), "Removing an existing element should return true");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
        assertEquals(0, set.size(), "Size should be 0 after removal");
    }

    /**
     * Verify that the Collection‑based constructor respects emptiness.
     */
    @Test
    void collectionConstructor_isEmpty_behaviour() {
        // Empty collection → empty set
        ConcurrentSet<Integer> emptyFromCollection = new ConcurrentSet<>(Arrays.asList());
        assertTrue(emptyFromCollection.isEmpty(), "Constructor with empty collection should produce an empty set");
        // Non‑empty collection → non‑empty set
        ConcurrentSet<Integer> nonEmpty = new ConcurrentSet<>(Arrays.asList(1, 2, 3));
        assertFalse(nonEmpty.isEmpty(), "Constructor with non‑empty collection should produce a non‑empty set");
        assertEquals(3, nonEmpty.size(), "Size should match the collection size");
    }

    /**
     * Verify that the Set‑based constructor respects emptiness.
     */
    @Test
    void setConstructor_isEmpty_behaviour() {
        // Empty Set
        Set<Integer> emptySrc = new HashSet<>();
        ConcurrentSet<Integer> emptyFromSet = new ConcurrentSet<>(emptySrc);
        assertTrue(emptyFromSet.isEmpty(), "Constructor with empty Set should produce an empty set");
        // Non‑empty Set
        Set<Integer> src = new HashSet<>(Arrays.asList(7, 8));
        ConcurrentSet<Integer> nonEmpty = new ConcurrentSet<>(src);
        assertFalse(nonEmpty.isEmpty(), "Constructor with non‑empty Set should produce a non‑empty set");
        assertEquals(2, nonEmpty.size(), "Size should match the source Set size");
    }

    /**
     * Verify that clear() resets the emptiness flag.
     */
    @Test
    void clear_resetsIsEmpty() {
        set.addAll(Arrays.asList(10, 20, 30));
        assertFalse(set.isEmpty(), "Set should not be empty after adding elements");
        set.clear();
        assertTrue(set.isEmpty(), "Set should be empty after clear()");
        assertEquals(0, set.size(), "Size should be 0 after clear()");
    }

    /**
     * Verify that adding {@code null} throws {@link NullPointerException}
     * and leaves the set empty.
     *
     * <p>This scenario is part of the JSON‑driven test cases but was not
     * covered by the original suite.</p>
     */
    @Test
    void addingNull_throwsNPE_andSetRemainsEmpty() {
        // The contract of ConcurrentSet states that null elements are not allowed.
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding null should throw NullPointerException");
        // After the failed add, the set must still be empty.
        assertTrue(set.isEmpty(), "Set should remain empty after a failed null addition");
        assertEquals(0, set.size(), "Size should remain 0 after a failed null addition");
    }
}

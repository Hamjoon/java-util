package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;

class CompactSet_remove_Test {

    private CompactSet<String> set;

    @BeforeEach
    void setupBeforeEach() {
        // Default CompactSet (compactSize = 80) – used for tests that stay in the array representation
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC
        set = null;
    }

    /**
     * Returns the current value of the private {@code val} field.
     */
    private Object getInternalVal(CompactSet<?> cs) throws Exception {
        Field f = CompactSet.class.getDeclaredField("val");
        f.setAccessible(true);
        return f.get(cs);
    }

    /**
     * Returns the sentinel string used for the empty set representation.
     */
    private String getEmptySetSentinel() throws Exception {
        Field f = CompactSet.class.getDeclaredField("EMPTY_SET");
        f.setAccessible(true);
        return (String) f.get(null);
    }

    /**
     * 1. Removing from an empty CompactSet **
     */
    @Test
    void removeFromEmptyReturnsFalse() {
        assertFalse(set.remove("anything"), "Removing from an empty set should return false");
        assertTrue(set.isEmpty(), "Set should still be empty");
    }

    /**
     * 2. Removing the sole element when internal representation is an Object[] **
     */
    @Test
    void removeSingleElementLeavesEmpty()throws Exception {
        assertTrue(set.add("only"));
        assertEquals(1, set.size());
        assertTrue(set.remove("only"), "Existing element should be removed");
        assertTrue(set.isEmpty(), "Set should be empty after removing the only element");
        // Verify internal representation collapsed to EMPTY_SET sentinel
        assertEquals(getEmptySetSentinel(), getInternalVal(set));
    }

    /**
     * 3. Removing a non‑existent element while in Object[] state **
     */
    @Test
    void removeNonExistingInArrayReturnsFalse() {
        set.add("a");
        set.add("b");
        assertEquals(2, set.size());
        assertFalse(set.remove("c"), "Removing a non‑existent element should return false");
        assertEquals(2, set.size(), "Size must stay unchanged");
    }

    /**
     * 4. Removing an element from an Object[] containing several items **
     */
    @Test
    void removeFromArrayMultipleElements() {
        set.add("first");
        set.add("second");
        set.add("third");
        assertEquals(3, set.size());
        assertTrue(set.remove("second"), "Existing element should be removed");
        assertEquals(2, set.size());
        assertFalse(set.contains("second"));
        assertTrue(set.contains("first"));
        assertTrue(set.contains("third"));
    }

    /**
     * 5. Removing from the Set representation (size > compactSize) **
     */
    @Test
    void removeFromSetWhenAboveCompactSize() {
        // Use a CompactSet with a tiny compactSize so we quickly switch to Set representation
        CompactSet<String> smallCompact = new CompactSet<String>() {

            @Override
            protected int compactSize() {
                // after 3 elements we will be in Set mode
                return 2;
            }
        };
        // Add three distinct elements → internal representation becomes a Set
        assertTrue(smallCompact.add("x"));
        assertTrue(smallCompact.add("y"));
        assertTrue(smallCompact.add("z"));
        assertTrue(smallCompact.size() > 2, "Set should be in Set representation");
        // Remove one element
        assertTrue(smallCompact.remove("y"));
        assertEquals(2, smallCompact.size());
        assertFalse(smallCompact.contains("y"));
        assertTrue(smallCompact.contains("x"));
        assertTrue(smallCompact.contains("z"));
    }

    /**
     * 6. Removing from Set representation causes a downgrade back to Object[] **
     */
    @Test
    void removeFromSetTriggersDowngradeToArray() {
        CompactSet<String> smallCompact = new CompactSet<String>() {

            @Override
            protected int compactSize() {
                // threshold for switching to Set
                return 2;
            }
        };
        // Fill to Set representation
        smallCompact.add("one");
        smallCompact.add("two");
        // now using Set internally
        smallCompact.add("three");
        // Remove one element – size becomes equal to compactSize (2) → should downgrade to Object[]
        assertTrue(smallCompact.remove("three"));
        assertEquals(2, smallCompact.size());
        // The internal state is now an Object[]; we verify behavior through the public API
        assertTrue(smallCompact.contains("one"));
        assertTrue(smallCompact.contains("two"));
        assertFalse(smallCompact.contains("three"));
    }

    /**
     * Object[] branch - single element removal (len == 1) **
     */
    @Test
    void objectArraySingleElementRemovalCollapsesToEmptySentinel() throws Exception {
        // Prepare a CompactSet that holds exactly one element in an Object[]
        assertTrue(set.add("a"));
        assertEquals(1, set.size());
        // Verify internal representation is indeed an Object[]
        Object internal = getInternalVal(set);
        assertTrue(internal instanceof Object[], "Internal representation should be an Object[]");
        assertArrayEquals(new Object[] { "a" }, (Object[]) internal);
        // Remove the sole element
        assertTrue(set.remove("a"), "Removal should succeed");
        assertTrue(set.isEmpty(), "Set should be empty after removal");
        // Confirm that internal val switched to the EMPTY_SET sentinel
        assertEquals(getEmptySetSentinel(), getInternalVal(set));
    }

    /**
     * Object[] branch - multiple elements removal (len > 1) **
     */
    @Test
    void objectArrayMultipleElementsRemovalPreservesOrder() throws Exception {
        // Populate with three elements
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));
        assertEquals(3, set.size());
        // Remove the middle element "b"
        assertTrue(set.remove("b"), "Removal of existing element should return true");
        assertEquals(2, set.size());
        // Verify internal array now contains ["a","c"] in that order
        Object internal = getInternalVal(set);
        assertTrue(internal instanceof Object[], "Internal representation should still be an Object[]");
        Object[] arr = (Object[]) internal;
        assertArrayEquals(new Object[] { "a", "c" }, arr, "Remaining elements should preserve original order");
    }

    /**
     * Object[] branch - removal of non‑existing element **
     */
    @Test
    void objectArrayRemovalNonExistingLeavesStateUnchanged() throws Exception {
        assertTrue(set.add("x"));
        assertTrue(set.add("y"));
        assertEquals(2, set.size());
        // Capture internal state before removal attempt
        Object before = getInternalVal(set);
        assertTrue(before instanceof Object[], "Should be in Object[] state before removal");
        // Attempt to remove a non‑present element
        assertFalse(set.remove("z"), "Removal of non‑existing element should return false");
        assertEquals(2, set.size(), "Size must remain unchanged");
        // Verify internal representation unchanged
        Object after = getInternalVal(set);
        assertSame(before, after, "Internal Object[] should be unchanged");
    }

    /**
     * Set branch - removal when size stays above compactSize **
     */
    @Test
    void setRemovalStaysInSetWhenAboveCompactSize() throws Exception {
        CompactSet<Integer> intSet = new CompactSet<Integer>() {

            @Override
            protected int compactSize() {
                // small threshold
                return 4;
            }
        };
        // Add 7 elements → internal representation is a Set
        for (int i = 1; i <= 7; i++) {
            assertTrue(intSet.add(i));
        }
        assertTrue(intSet.size() > 4, "Should be in Set representation");
        // Remove an existing element (100 is not present, choose 5)
        assertTrue(intSet.remove(5), "Existing element removal should return true");
        assertEquals(6, intSet.size(), "Size should be reduced by one");
        // Verify internal representation is still a Set
        Object internal = getInternalVal(intSet);
        assertTrue(internal instanceof Set, "Internal representation should remain a Set");
    }

    /**
     * Set branch - removal causing conversion to Object[] **
     */
    @Test
    void setRemovalTriggersDowngradeToObjectArray() throws Exception {
        CompactSet<String> smallCompact = new CompactSet<String>() {

            @Override
            protected int compactSize() {
                // threshold
                return 2;
            }
        };
        // Add three elements → internal representation becomes a Set
        smallCompact.add("a");
        smallCompact.add("b");
        smallCompact.add("c");
        assertTrue(smallCompact.size() > 2, "Should be using Set internally");
        // Remove one element to bring size down to compactSize (2)
        assertTrue(smallCompact.remove("c"));
        assertEquals(2, smallCompact.size());
        // Verify internal representation switched to an Object[] of length 2
        Object internal = getInternalVal(smallCompact);
        assertTrue(internal instanceof Object[], "Internal representation should have downgraded to Object[]");
        Object[] arr = (Object[]) internal;
        assertEquals(2, arr.length, "Array length should equal compactSize");
        // The remaining elements should be "a" and "b" (order not guaranteed for Set)
        assertTrue(Arrays.asList(arr).containsAll(Arrays.asList("a", "b")), "Array should contain the remaining elements");
    }

    /**
     * Set branch - removal of non‑existing element **
     */
    @Test
    void setRemovalNonExistingLeavesStateUnchanged() throws Exception {
        CompactSet<String> smallCompact = new CompactSet<String>() {

            @Override
            protected int compactSize() {
                return 2;
            }
        };
        // Populate to Set representation
        smallCompact.add("x");
        smallCompact.add("y");
        smallCompact.add("z");
        assertTrue(smallCompact.size() > 2, "Should be using Set internally");
        // Capture internal state before removal attempt
        Object before = getInternalVal(smallCompact);
        assertTrue(before instanceof Set, "Should be in Set state before removal");
        // Attempt to remove a missing element
        assertFalse(smallCompact.remove("missing"), "Removal of non‑existing element should return false");
        assertEquals(3, smallCompact.size(), "Size should stay unchanged");
        // Verify internal representation unchanged
        Object after = getInternalVal(smallCompact);
        assertSame(before, after, "Internal Set should be unchanged");
    }

    /**
     * Null item removal when present (Object[] representation) **
     */
    @Test
    void nullRemovalFromObjectArray() throws Exception {
        // Add null and a regular element
        assertTrue(set.add(null));
        assertTrue(set.add("x"));
        assertEquals(2, set.size());
        // Remove null
        assertTrue(set.remove(null), "Removing null should succeed");
        assertEquals(1, set.size());
        assertFalse(set.contains(null));
        assertTrue(set.contains("x"));
        // Verify internal array now contains only "x"
        Object internal = getInternalVal(set);
        assertTrue(internal instanceof Object[], "Should still be using Object[]");
        assertArrayEquals(new Object[] { "x" }, (Object[]) internal);
    }

    /**
     * Null item removal when present (Set representation) **
     */
    @Test
    void nullRemovalFromSetRepresentation() throws Exception {
        CompactSet<String> smallCompact = new CompactSet<String>() {

            @Override
            protected int compactSize() {
                return 2;
            }
        };
        // Force Set representation by adding three distinct elements plus a null
        smallCompact.add("a");
        smallCompact.add("b");
        smallCompact.add("c");
        smallCompact.add(null);
        assertTrue(smallCompact.size() > 2, "Should be using Set internally");
        // Remove null
        assertTrue(smallCompact.remove(null), "Removing null from Set should succeed");
        assertEquals(3, smallCompact.size());
        assertFalse(smallCompact.contains(null));
        // Since size (3) > compactSize (2), internal representation should remain a Set
        Object internal = getInternalVal(smallCompact);
        assertTrue(internal instanceof Set, "Internal representation should still be a Set after null removal");
    }
}
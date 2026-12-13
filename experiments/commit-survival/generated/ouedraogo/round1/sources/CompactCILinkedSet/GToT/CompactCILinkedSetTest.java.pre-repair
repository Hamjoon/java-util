package com.cedarsoftware.util;

import org.junit.Test;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import static org.junit.Assert.*;

public class CompactCILinkedSetTest {

    /*** 1. Test the no‑arg constructor creates an empty set ***/
    @Test
    public void testEmptyConstructor() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size should be 0", 0, set.size());
    }

    /*** 2. Test construction from a collection ***/
    @Test
    public void testCollectionConstructor() {
        List<String> src = new ArrayList<>();
        src.add("Alpha");
        src.add("Beta");
        src.add("alpha");   // duplicate ignoring case
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>(src);
        // Because the set is case‑insensitive, "Alpha" and "alpha" collapse to one entry
        assertEquals("Duplicate (case‑insensitive) values should be collapsed", 2, set.size());
        assertTrue(set.contains("ALPHA"));
        assertTrue(set.contains("beta"));
    }

    /*** 3. Basic add / contains behaviour, including case‑insensitivity ***/
    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        assertTrue("First add should succeed", set.add("Apple"));
        assertTrue("Set should contain the exact value added", set.contains("Apple"));
        assertTrue("Set should be case‑insensitive (lowercase query)", set.contains("apple"));
        assertTrue("Set should be case‑insensitive (uppercase query)", set.contains("APPLE"));
        // Adding a duplicate with different case must not increase size
        assertFalse("Adding a case‑insensitive duplicate must return false", set.add("aPPLe"));
        assertEquals("Size must remain 1 after duplicate add", 1, set.size());
    }

    /*** 4. Verify removal works case‑insensitively ***/
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("Banana");
        assertTrue("Set should contain the element before removal", set.contains("banana"));
        assertTrue("Removal using different case should succeed", set.remove("BANANA"));
        assertFalse("Set should no longer contain the element after removal", set.contains("banana"));
        assertEquals("Size must be 0 after removal", 0, set.size());
    }

    /*** 5. Ensure clear empties the collection ***/
    @Test
    public void testClear() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        set.add("One");
        set.add("Two");
        set.add("Three");
        assertEquals("Pre‑clear size", 3, set.size());
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size after clear must be 0", 0, set.size());
    }

    /*** 6. Verify that after exceeding compactSize() the internal delegate is a
     *     CaseInsensitiveSet preserving insertion order ***/
    @Test
    public void testInsertionOrderAndSwitchToLinkedSet() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        int compact = set.compactSize();               // protected, accessible because test is in same package
        // Add enough elements to trigger the switch (> compactSize)
        for (int i = 0; i <= compact; i++) {
            set.add("key" + i);
        }
        // Verify size is as expected
        assertEquals("Size after adding compactSize+1 elements", compact + 1, set.size());

        // Now add a few more elements with mixed case to test ordering & case‑insensitivity
        set.add("Zebra");
        set.add("zebra"); // duplicate case‑insensitive, should not increase size

        // Expected order: key0, key1, ..., keyN, Zebra
        List<String> expectedOrder = new ArrayList<>();
        for (int i = 0; i <= compact; i++) {
            expectedOrder.add("key" + i);
        }
        expectedOrder.add("Zebra");

        Iterator<String> it = set.iterator();
        for (String expected : expectedOrder) {
            assertTrue("Iterator should have next element", it.hasNext());
            String actual = it.next();
            assertEquals("Elements must appear in insertion order", expected, actual);
        }
        assertFalse("Iterator should be exhausted", it.hasNext());

        // Ensure case‑insensitive duplicate was ignored
        assertEquals("Final size must reflect duplicate removal", compact + 2, set.size());
    }

    /*** 7. Edge case: passing a null collection to the collection constructor ***/
    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullCollection() {
        new CompactCILinkedSet<String>(null);
    }

    /*** 8. Edge case: adding null element (behavior defined by CompactSet) ***/
    @Test
    public void testAddNullElement() {
        CompactCILinkedSet<String> set = new CompactCILinkedSet<>();
        try {
            boolean added = set.add(null);
            // If the implementation allows null, it should be stored and size become 1
            if (added) {
                assertTrue("Set should contain null after successful add", set.contains(null));
                assertEquals("Size should be 1 after adding null", 1, set.size());
            } else {
                // If null is rejected, size stays 0 and contains(null) is false
                assertFalse("Set should not contain null when add returns false", set.contains(null));
                assertEquals("Size should remain 0 when null is not added", 0, set.size());
            }
        } catch (NullPointerException npe) {
            // Acceptable behaviour – CompactSet may reject nulls with NPE
            // Test passes because exception is expected for this edge case
        }
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_11_STest {

    @Test
    public void testCompactSizeBehavior() {
        CompactSet<Integer> set = new CompactSet<>();

        // For a newly created set the internal capacity is implementation‑defined,
        // but it must never be smaller than the logical size.
        assertTrue("compactSize must be >= size for empty set", set.compactSize() >= set.size());

        // Add a couple of distinct elements
        set.add(1);
        set.add(2);
        assertEquals("Logical size after two adds", 2, set.size());
        assertTrue("compactSize must be >= size after additions", set.compactSize() >= set.size());

        // Remove one element – compactSize should still be >= size
        set.remove(1);
        assertEquals("Logical size after removal", 1, set.size());
        assertTrue("compactSize must be >= size after removal", set.compactSize() >= set.size());

        // Adding a duplicate must not change the logical size
        set.add(2);
        assertEquals("Logical size after duplicate add", 1, set.size());
        assertTrue("compactSize must be >= size after duplicate add", set.compactSize() >= set.size());

        // Add many more elements to force internal growth
        for (int i = 3; i <= 20; i++) {
            set.add(i);
        }
        int expectedSize = 19; // elements 2..20
        assertEquals("Logical size after bulk addition", expectedSize, set.size());
        assertTrue("compactSize must be >= size after bulk addition", set.compactSize() >= set.size());

        // If the implementation provides a compact() operation, after invoking it the
        // internal capacity should shrink to exactly the logical size.
        try {
            // CompactSet has a compact() method that reduces internal storage.
            set.compact();
            assertEquals("After compact() internal capacity should equal logical size",
                    set.size(), set.compactSize());
        } catch (NoSuchMethodError | UnsupportedOperationException e) {
            // compact() not available – just verify the invariant still holds.
            assertTrue("compactSize must be >= size when compact() is unavailable",
                    set.compactSize() >= set.size());
        }
    }
}

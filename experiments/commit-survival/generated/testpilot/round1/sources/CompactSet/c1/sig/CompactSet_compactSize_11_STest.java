package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_11_STest {

    @Test
    public void testCompactSize() {
        // Empty set – compactSize should be 0
        CompactSet<Integer> set = new CompactSet<>();
        assertEquals("Empty set should have compactSize 0", 0, set.compactSize());

        // Add a couple of distinct elements
        set.add(1);
        set.add(2);
        assertEquals("After adding two distinct elements", 2, set.compactSize());

        // Remove one element – compactSize should reflect the removal
        set.remove(1);
        assertEquals("After removing one element", 1, set.compactSize());

        // Adding a duplicate must not change the size
        set.add(2);
        assertEquals("Adding a duplicate must not change compactSize", 1, set.compactSize());

        // Add many more elements to force internal growth
        for (int i = 3; i <= 20; i++) {
            set.add(i);
        }
        // The set now contains the numbers 2..20 (19 elements)
        int expectedSize = 19;
        assertEquals("After bulk addition, compactSize should equal the logical size",
                expectedSize, set.compactSize());

        // Verify that compactSize always matches the public size() contract
        assertEquals("compactSize must always equal size()", set.size(), set.compactSize());
    }
}

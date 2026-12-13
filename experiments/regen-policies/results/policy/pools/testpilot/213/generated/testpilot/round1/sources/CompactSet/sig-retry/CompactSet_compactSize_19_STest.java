package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_19_STest {

    @Test
    public void testCompactSize() {
        // Empty set – compactSize should be at least the logical size (0)
        CompactSet<String> emptySet = new CompactSet<>();
        assertEquals("Empty set size()", 0, emptySet.size());
        assertTrue("Empty set compactSize() >= size()", emptySet.compactSize() >= emptySet.size());

        // Add a few elements – compactSize should be at least the logical size
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("After adds, size()", 3, set.size());
        assertTrue("After adds, compactSize() >= size()", set.compactSize() >= set.size());

        // Remove one element – compactSize should still be at least the current logical size
        set.remove("beta");
        assertEquals("After remove, size()", 2, set.size());
        assertTrue("After remove, compactSize() >= size()", set.compactSize() >= set.size());

        // Add more elements to trigger internal growth and ensure compactSize stays in sync
        for (int i = 0; i < 50; i++) {
            set.add("elem-" + i);
        }
        int expectedSize = 2 + 50; // two remaining from earlier + 50 new
        assertEquals("After bulk adds, size()", expectedSize, set.size());
        assertTrue("After bulk adds, compactSize() >= size()", set.compactSize() >= set.size());

        // Clear the set – size should be 0 and compactSize should be at least 0
        set.clear();
        assertEquals("After clear, size()", 0, set.size());
        assertTrue("After clear, compactSize() >= size()", set.compactSize() >= set.size());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_19_STest {

    @Test
    public void testCompactSize() {
        // Empty set – compactSize should be 0
        CompactSet<String> emptySet = new CompactSet<>();
        assertEquals("Empty set compactSize()", 0, emptySet.compactSize());
        assertEquals("Empty set size()", 0, emptySet.size());

        // Add a few elements – compactSize should equal size()
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        assertEquals("After adds, size()", 3, set.size());
        assertEquals("After adds, compactSize()", 3, set.compactSize());

        // Remove one element – compactSize should still reflect the current logical size
        set.remove("beta");
        assertEquals("After remove, size()", 2, set.size());
        assertEquals("After remove, compactSize()", 2, set.compactSize());

        // Add more elements to trigger internal growth and ensure compactSize stays in sync
        for (int i = 0; i < 50; i++) {
            set.add("elem-" + i);
        }
        int expectedSize = 2 + 50; // two remaining from earlier + 50 new
        assertEquals("After bulk adds, size()", expectedSize, set.size());
        assertEquals("After bulk adds, compactSize()", expectedSize, set.compactSize());

        // Clear the set – both size and compactSize should be 0
        set.clear();
        assertEquals("After clear, size()", 0, set.size());
        assertEquals("After clear, compactSize()", 0, set.compactSize());
    }
}

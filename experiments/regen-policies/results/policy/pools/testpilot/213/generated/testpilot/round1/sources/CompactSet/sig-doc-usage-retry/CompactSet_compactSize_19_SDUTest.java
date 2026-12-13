package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_19_SDUTest {

    @Test
    public void testCompactSize() {
        // Build a CompactSet without specifying a compact size – the default should be a
        // non‑negative value (the exact default is an implementation detail).
        CompactSet<String> defaultSet = CompactSet.<String>builder().build();
        int defaultCompactSize = defaultSet.compactSize();
        assertTrue("Default compact size should be non‑negative", defaultCompactSize >= 0);

        // Build a CompactSet with an explicit compact size and verify that the protected
        // method returns the value we supplied, subject to the implementation‑defined
        // upper bound (currently 50).  The builder caps the compact size at 50, so we
        // compute the expected value accordingly.
        int requestedCompactSize = 77;
        int expectedCompactSize = Math.min(requestedCompactSize, 50); // 50 is the current max
        CompactSet<String> customSet = CompactSet.<String>builder()
                .compactSize(requestedCompactSize)
                .build();

        assertEquals("compactSize() should return the value supplied via the builder " +
                     "(capped at the implementation‑defined maximum)",
                     expectedCompactSize, customSet.compactSize());
    }
}

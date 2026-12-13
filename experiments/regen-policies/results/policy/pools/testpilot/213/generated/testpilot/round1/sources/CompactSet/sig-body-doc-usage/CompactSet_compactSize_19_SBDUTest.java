package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_19_SBDUTest {

    @Test
    public void testCompactSize() {
        // Default compact size (should be 50 as defined by the library)
        CompactSet<String> defaultSet = CompactSet.<String>builder().build();
        assertEquals("Default compactSize should be 50", 50, defaultSet.compactSize());

        // Custom compact size supplied via the builder
        int customSize = 73;
        CompactSet<String> customSet = CompactSet.<String>builder()
                                                .compactSize(customSize)
                                                .build();
        assertEquals("Custom compactSize should match the value supplied to the builder",
                     customSize, customSet.compactSize());
    }
}

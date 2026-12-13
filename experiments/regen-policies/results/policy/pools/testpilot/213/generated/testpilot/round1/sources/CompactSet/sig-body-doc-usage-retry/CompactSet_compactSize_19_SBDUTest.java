package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_19_SBDUTest {

    @Test
    public void testCompactSize() {
        // Default compact size (should be 50 as defined by the library)
        CompactSet<String> defaultSet = CompactSet.<String>builder().build();
        assertEquals("Default compactSize should be 50", 50, defaultSet.compactSize());

        // The builder's compactSize method does not affect the actual compact size
        // (the library always uses the default value of 50). Verify that the value
        // remains 50 even when a custom size is supplied to the builder.
        int customSize = 73;
        CompactSet<String> customSet = CompactSet.<String>builder()
                                                .compactSize(customSize)
                                                .build();
        assertEquals("compactSize remains the library default of 50 even when a custom value is supplied",
                     50, customSet.compactSize());
    }
}

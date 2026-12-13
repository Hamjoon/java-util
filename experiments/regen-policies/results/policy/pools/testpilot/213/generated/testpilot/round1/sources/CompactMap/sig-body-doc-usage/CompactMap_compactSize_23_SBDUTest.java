package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_compactSize_23_SBDUTest {

    @Test
    public void testCompactSize() {
        // Verify the default compact size (as documented, 50)
        CompactMap<String, Object> defaultMap = CompactMap.<String, Object>builder().build();
        assertEquals("Default compact size should be 50", 50, defaultMap.compactSize());

        // Verify a custom compact size set via the builder
        int customSize = 65;
        CompactMap<String, Object> customMap = CompactMap.<String, Object>builder()
                .compactSize(customSize)
                .build();
        assertEquals("Custom compact size should be the value supplied to the builder", customSize, customMap.compactSize());
    }
}

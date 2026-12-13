package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_compactSize_19_SBDTest {

    @Test
    public void testCompactSize() {
        // Default implementation – should return CompactMap.DEFAULT_COMPACT_SIZE (normally 50)
        CompactSet<Object> defaultSet = new CompactSet<Object>() {};
        int defaultSize = defaultSet.compactSize();
        assertEquals(CompactMap.DEFAULT_COMPACT_SIZE, defaultSize);

        // Subclass that overrides compactSize()
        CompactSet<Object> customSet = new CompactSet<Object>() {
            @Override
            protected int compactSize() {
                return 10;
            }
        };
        int overriddenSize = customSet.compactSize();
        assertEquals(10, overriddenSize);
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_isDefaultCompactSet_1_SBTest {

    @Test
    public void testIsDefaultCompactSet() {
        // Create a CompactSet with the library's default configuration.
        CompactSet<String> defaultSet = new CompactSet<>();

        // The method should recognise the default configuration.
        assertTrue("A freshly‑created CompactSet should be identified as the default configuration",
                defaultSet.isDefaultCompactSet());
    }
}

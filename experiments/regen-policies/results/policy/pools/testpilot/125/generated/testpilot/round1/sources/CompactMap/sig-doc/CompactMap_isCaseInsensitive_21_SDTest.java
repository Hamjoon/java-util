package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_isCaseInsensitive_21_SDTest {

    @Test
    public void testIsCaseInsensitive() {
        // Default CompactMap should be case‑sensitive (i.e., isCaseInsensitive() returns false)
        CompactMap defaultMap = new CompactMap();
        assertFalse("Default CompactMap should not be case‑insensitive", defaultMap.isCaseInsensitive());

        // Subclass that overrides the protected method to be case‑insensitive
        class CaseInsensitiveMap extends CompactMap {
            @Override
            protected boolean isCaseInsensitive() {
                return true;
            }
        }

        CompactMap ciMap = new CaseInsensitiveMap();
        assertTrue("Overridden CompactMap should be case‑insensitive", ciMap.isCaseInsensitive());
    }
}

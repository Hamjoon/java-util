package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_STest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method for testing.
     */
    private static class TestMap extends CompactCILinkedMap {
        TestMap() {
            super();                 // default – case‑sensitive
        }

        TestMap(boolean caseInsensitive) {
            super(caseInsensitive); // explicit flag
        }

        /** Exposes the protected method. */
        boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Default construction should be case‑sensitive (i.e., false)
        TestMap defaultMap = new TestMap();
        assertFalse("Default map should be case‑sensitive", defaultMap.exposeIsCaseInsensitive());

        // Explicitly request a case‑insensitive map
        TestMap ciMap = new TestMap(true);
        assertTrue("Map constructed with true should be case‑insensitive", ciMap.exposeIsCaseInsensitive());

        // Explicitly request a case‑sensitive map
        TestMap csMap = new TestMap(false);
        assertFalse("Map constructed with false should be case‑sensitive", csMap.exposeIsCaseInsensitive());
    }
}

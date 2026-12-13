package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_SBTest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method as public.
     */
    private static class ExposedMap extends CompactCILinkedMap<Object, Object> {
        public boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        ExposedMap map = new ExposedMap();
        // The contract (as per source comment) states that isCaseInsensitive() always returns true.
        assertTrue("CompactCILinkedMap should be case‑insensitive", map.exposeIsCaseInsensitive());
    }
}

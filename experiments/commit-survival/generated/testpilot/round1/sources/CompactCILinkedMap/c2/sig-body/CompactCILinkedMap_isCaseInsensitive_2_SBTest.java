package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCILinkedMap_isCaseInsensitive_2_SBTest {

    /**
     * Subclass that exposes the protected {@code isCaseInsensitive()} method for testing.
     */
    private static class TestableCompactCILinkedMap extends CompactCILinkedMap<Object, Object> {
        boolean exposeIsCaseInsensitive() {
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        TestableCompactCILinkedMap map = new TestableCompactCILinkedMap();
        // The contract (as per source comment) states that the method always returns true.
        assertTrue("CompactCILinkedMap should be case‑insensitive by default", map.exposeIsCaseInsensitive());
    }
}

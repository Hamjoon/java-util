package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactCIHashMap_useCopyIterator_3_SBTest {

    // Subclass that simply exposes the protected method without changing its behavior
    private static class ExposedMap extends CompactCIHashMap<String, String> {
        public boolean exposeUseCopyIterator() {
            // Calls the protected method as‑is; no overriding involved.
            return useCopyIterator();
        }
    }

    // Subclass that overrides the protected method to return true, then exposes it
    private static class OverriddenMap extends CompactCIHashMap<String, String> {
        @Override
        protected boolean useCopyIterator() {
            return true;
        }

        public boolean exposeUseCopyIterator() {
            // Calls the (potentially overridden) protected method, not the superclass version.
            return useCopyIterator();
        }
    }

    @Test
    public void testUseCopyIterator() {
        // Verify the default implementation returns false
        ExposedMap defaultMap = new ExposedMap();
        assertFalse("Default useCopyIterator() should return false", defaultMap.exposeUseCopyIterator());

        // Verify that an overriding subclass can change the return value to true
        OverriddenMap overriddenMap = new OverriddenMap();
        assertTrue("Overridden useCopyIterator() should return true", overriddenMap.exposeUseCopyIterator());
    }
}

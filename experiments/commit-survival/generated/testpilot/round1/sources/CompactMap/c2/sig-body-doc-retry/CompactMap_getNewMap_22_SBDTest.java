package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The test uses a concrete subclass that makes the method public so it can be invoked.
 */
public class CompactMap_getNewMap_22_SBDTest {

    /**
     * A concrete subclass of {@link CompactMap} that exposes {@code getNewMap()}
     * and forces a known {@code compactSize()} value.
     *
     * The {@code compactSize()} value is provided via a static constant so that it is
     * available during the superclass constructor execution (field initialisation occurs
     * after the super‑constructor call, which would otherwise cause {@code compactSize()}
     * to return the default value 0 and trigger an {@code IllegalStateException}).
     */
    private static class TestCompactMap extends CompactMap<Integer, String> {
        private static final int FORCED_COMPACT_SIZE = 3;   // must be >= 2

        // No‑arg constructor – the superclass constructor runs first,
        // but {@code compactSize()} will already return the correct constant.
        TestCompactMap() {
            super();
        }

        @Override
        protected int compactSize() {
            return FORCED_COMPACT_SIZE;
        }

        /** Exposes the protected method for testing. */
        public Map<Integer, String> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create a CompactMap with a known compact size (3)
        TestCompactMap map = new TestCompactMap();

        // Act – obtain two separate maps via the protected method
        Map<Integer, String> first = map.exposeGetNewMap();
        Map<Integer, String> second = map.exposeGetNewMap();

        // Assert – both maps are non‑null, empty, and distinct instances
        assertNotNull("First map should not be null", first);
        assertNotNull("Second map should not be null", second);
        assertTrue("First map should be empty", first.isEmpty());
        assertTrue("Second map should be empty", second.isEmpty());
        assertNotSame("Each call should return a new map instance", first, second);

        // Assert – the returned maps are concrete HashMap instances
        assertTrue("Returned map should be a HashMap", first instanceof HashMap);
        assertTrue("Returned map should be a HashMap", second instanceof HashMap);

        // Additional behavioural check:
        // Adding (compactSize + 1) entries should succeed without errors.
        int compactSize = 3;
        for (int i = 0; i < compactSize + 1; i++) {
            first.put(i, "value" + i);
        }
        assertEquals("Map should contain compactSize+1 entries", compactSize + 1, first.size());
    }
}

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
public class CompactMap_getNewMap_22_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code getNewMap()} method
     * and allows us to control the value returned by {@code compactSize()}.
     */
    private static class TestCompactMap extends CompactMap<String, Integer> {
        private final int compactSize;

        TestCompactMap(int compactSize) {
            this.compactSize = compactSize;
        }

        @Override
        protected int compactSize() {
            return compactSize;
        }

        /** Exposes the protected method for testing. */
        public Map<String, Integer> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create a CompactMap with a known compactSize value.
        int expectedCompactSize = 7;
        TestCompactMap map = new TestCompactMap(expectedCompactSize);

        // Act – obtain a new map via the exposed method.
        Map<String, Integer> newMap1 = map.exposeGetNewMap();
        Map<String, Integer> newMap2 = map.exposeGetNewMap();

        // Assert – the returned map is not null.
        assertNotNull("getNewMap() should never return null", newMap1);

        // Assert – the map is empty initially.
        assertTrue("New map should be empty", newMap1.isEmpty());

        // Assert – the concrete implementation is a HashMap (as per source comment).
        assertTrue("New map should be a HashMap",
                newMap1 instanceof HashMap);

        // Assert – each call returns a distinct map instance.
        assertNotSame("Each call to getNewMap() must return a new map instance",
                newMap1, newMap2);

        // Additional sanity check: inserting into one map does not affect the other.
        newMap1.put("key", 42);
        assertTrue("First map should contain the inserted entry", newMap1.containsKey("key"));
        assertFalse("Second map must remain empty", newMap2.containsKey("key"));
    }
}

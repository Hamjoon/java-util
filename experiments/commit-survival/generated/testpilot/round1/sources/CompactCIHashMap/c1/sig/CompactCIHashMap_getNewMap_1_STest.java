package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCIHashMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactCIHashMap_getNewMap_1_STest {

    /** Simple subclass that makes the protected method visible for testing. */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        /** Exposes the protected {@code getNewMap()} method. */
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create a testable map instance
        TestableCompactCIHashMap<String, String> map = new TestableCompactCIHashMap<>();

        // Act – obtain two fresh maps via the protected method
        Map<String, String> newMap1 = map.exposeGetNewMap();
        Map<String, String> newMap2 = map.exposeGetNewMap();

        // Assert – the returned maps are non‑null and empty
        assertNotNull("First map returned by getNewMap() must not be null", newMap1);
        assertNotNull("Second map returned by getNewMap() must not be null", newMap2);
        assertTrue("First map should be empty", newMap1.isEmpty());
        assertTrue("Second map should be empty", newMap2.isEmpty());

        // Assert – each call returns a distinct instance
        assertNotSame("Each call to getNewMap() must return a new map instance", newMap1, newMap2);

        // Assert – the map is mutable (putting a value changes its size)
        newMap1.put("Key", "Value");
        assertEquals("Map size should be 1 after a put operation", 1, newMap1.size());
        assertFalse("Second map must remain unaffected by modifications to the first", newMap2.containsKey("Key"));
    }
}

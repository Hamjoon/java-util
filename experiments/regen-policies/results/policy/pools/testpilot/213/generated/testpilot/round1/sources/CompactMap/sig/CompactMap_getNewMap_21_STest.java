package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getNewMap_21_STest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange – create a CompactMap with one entry
        TestCompactMap<String, Integer> compactMap = new TestCompactMap<>();
        compactMap.put("existing", 42);

        // Act – obtain a fresh map via the protected method
        Map<String, Integer> freshMap = compactMap.exposeGetNewMap();

        // Assert – the returned map is non‑null and empty
        assertNotNull("getNewMap() should not return null", freshMap);
        assertTrue("The new map should be empty", freshMap.isEmpty());

        // Adding to the fresh map must not affect the original CompactMap
        freshMap.put("newKey", 99);
        assertFalse("Original CompactMap must not contain the key added to the fresh map",
                compactMap.containsKey("newKey"));
        assertEquals("Original CompactMap must still contain its original entry",
                Integer.valueOf(42), compactMap.get("existing"));

        // The fresh map must be mutable and contain the added entry
        assertEquals("Fresh map must contain the entry that was added",
                Integer.valueOf(99), freshMap.get("newKey"));

        // A second call must return a distinct map instance
        Map<String, Integer> secondFreshMap = compactMap.exposeGetNewMap();
        assertNotSame("Each call to getNewMap() should return a new map instance",
                freshMap, secondFreshMap);
        assertTrue("The second fresh map should also be empty initially", secondFreshMap.isEmpty());
    }
}

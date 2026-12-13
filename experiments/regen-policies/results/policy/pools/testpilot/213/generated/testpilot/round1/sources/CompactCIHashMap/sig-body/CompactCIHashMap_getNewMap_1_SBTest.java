package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactCIHashMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactCIHashMap_getNewMap_1_SBTest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestableCompactCIHashMap<K, V> extends CompactCIHashMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create a testable map instance
        TestableCompactCIHashMap<String, Integer> map = new TestableCompactCIHashMap<>();

        // Act: obtain a fresh internal map via the protected method
        Map<String, Integer> newMap = map.exposeGetNewMap();

        // Assert: the returned map is not null and is empty
        assertNotNull("getNewMap() should not return null", newMap);
        assertTrue("The new map should be empty", newMap.isEmpty());

        // Assert: the returned map is a case‑insensitive map (key lookup ignores case)
        newMap.put("Key", 42);
        assertEquals("Case‑insensitive lookup should succeed", Integer.valueOf(42), newMap.get("key"));
        assertEquals("Case‑insensitive lookup should succeed", Integer.valueOf(42), newMap.get("KEY"));

        // Ensure that modifications to the new map do not affect the outer CompactCIHashMap instance
        assertTrue("Original CompactCIHashMap should still be empty", map.isEmpty());

        // Verify that the new map reports the correct size after insertion
        assertEquals("New map should contain exactly one entry", 1, newMap.size());
    }
}

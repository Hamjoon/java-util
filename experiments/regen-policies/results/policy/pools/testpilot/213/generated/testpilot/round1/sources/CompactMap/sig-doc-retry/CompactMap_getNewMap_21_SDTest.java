package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactMap_getNewMap_21_SDTest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} visible for testing.
     */
    private static class TestCompactMap<K, V> extends CompactMap<K, V> {
        // Use the default constructor of CompactMap – the original test tried to pass an
        // int, but CompactMap does not have a constructor that accepts an int; it expects
        // either no arguments or a Map. The default constructor is sufficient for the
        // purpose of this test.
        TestCompactMap() {
            super();
        }

        /**
         * Exposes the protected {@code getNewMap()} method.
         */
        Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create a CompactMap (default compact size is fine for this test)
        TestCompactMap<String, Integer> compactMap = new TestCompactMap<>();

        // Act: obtain a new backing map via the exposed method
        Map<String, Integer> firstMap = compactMap.exposeGetNewMap();

        // Assert: the map is non‑null, empty, and of the default type (HashMap)
        assertNotNull("getNewMap() should never return null", firstMap);
        assertTrue("The new map should be empty", firstMap.isEmpty());
        assertTrue("The default backing map should be a HashMap",
                firstMap instanceof HashMap);

        // Act again to ensure a fresh instance is created each call
        Map<String, Integer> secondMap = compactMap.exposeGetNewMap();

        // Assert: the two maps are distinct objects
        assertNotSame("Each call to getNewMap() should return a new instance",
                firstMap, secondMap);
    }
}

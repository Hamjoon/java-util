package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The test uses a concrete subclass that exposes the method for verification.
 */
public class CompactMap_getNewMap_20_SBDTest {

    /**
     * Simple concrete subclass that makes {@code getNewMap()} accessible.
     */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        // No‑arg constructor delegates to the super class.
        ExposedCompactMap() {
            super();
        }

        /**
         * Exposes the protected {@code getNewMap()} method for testing.
         */
        Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        // Arrange: create an instance of the concrete subclass.
        ExposedCompactMap<String, Integer> compactMap = new ExposedCompactMap<>();

        // Act: obtain two separate map instances via the protected method.
        Map<String, Integer> map1 = compactMap.exposeGetNewMap();
        Map<String, Integer> map2 = compactMap.exposeGetNewMap();

        // Assert: both maps are non‑null.
        assertNotNull("First map should not be null", map1);
        assertNotNull("Second map should not be null", map2);

        // Assert: both maps are empty upon creation.
        assertTrue("First map should be empty", map1.isEmpty());
        assertTrue("Second map should be empty", map2.isEmpty());

        // Assert: each call returns a distinct instance.
        assertNotSame("Each call should return a new map instance", map1, map2);

        // Assert: the concrete type is HashMap (the default implementation).
        assertThat("Map implementation should be HashMap", map1, Matchers.instanceOf(HashMap.class));
        assertThat("Map implementation should be HashMap", map2, Matchers.instanceOf(HashMap.class));

        // Additional sanity check: modifications to one map do not affect the other.
        map1.put("key", 42);
        assertEquals("Map1 should contain the inserted entry", Integer.valueOf(42), map1.get("key"));
        assertFalse("Map2 should remain empty after modifying Map1", map2.containsKey("key"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#equals(Object)} implementation.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SDUTest {

    @Test
    public void testEquals() {
        // Create two independent maps with identical content.
        // AbstractConcurrentNullSafeMap requires a backing ConcurrentMap in its constructor.
        AbstractConcurrentNullSafeMap<String, String> mapA =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};
        AbstractConcurrentNullSafeMap<String, String> mapB =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {};

        mapA.put("one", "1");
        mapA.put("two", null);          // test handling of null values
        mapA.put("three", "3");

        mapB.put("one", "1");
        mapB.put("two", null);
        mapB.put("three", "3");

        // Reflexive
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Symmetric and content‑based equality
        assertTrue("Maps with identical entries must be equal", mapA.equals(mapB));
        assertTrue("Equality must be symmetric", mapB.equals(mapA));

        // Different content – change a value
        mapB.put("three", "different");
        assertFalse("Maps with different values must not be equal", mapA.equals(mapB));
        assertFalse("Equality must be symmetric for unequal maps", mapB.equals(mapA));

        // Different content – remove a key
        mapB.remove("three");
        mapB.put("three", "3"); // restore original value
        mapB.remove("one");
        assertFalse("Maps with missing keys must not be equal", mapA.equals(mapB));

        // Comparison with null and unrelated type
        assertFalse("Map should not be equal to null", mapA.equals(null));
        assertFalse("Map should not be equal to an object of another type", mapA.equals("some string"));

        // Ensure that a map with the same entries but a different concrete implementation is still equal
        Map<String, String> hashMap = new java.util.HashMap<>();
        hashMap.putAll(mapA);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a standard Map with same entries",
                mapA.equals(hashMap));
        assertTrue("Standard Map should be equal to AbstractConcurrentNullSafeMap with same entries",
                hashMap.equals(mapA));
    }
}

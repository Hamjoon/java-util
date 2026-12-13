package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SBDUTest {

    @Test
    public void testEquals() {
        // Create two concrete instances of the abstract map via anonymous subclasses,
        // supplying a backing ConcurrentMap as required by the constructor.
        AbstractConcurrentNullSafeMap<String, Integer> mapA = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        AbstractConcurrentNullSafeMap<String, Integer> mapB = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // Populate both maps with identical entries
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("nullKey", null);

        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("nullKey", null);

        // Reflexive
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Symmetric with identical content
        assertTrue("Maps with same entries should be equal", mapA.equals(mapB));
        assertTrue("Symmetry: second map should equal first", mapB.equals(mapA));

        // Different size
        mapB.put("extra", 99);
        assertFalse("Maps with different sizes must not be equal", mapA.equals(mapB));
        mapB.remove("extra"); // restore size

        // Different value for an existing key
        mapB.put("two", 22);
        assertFalse("Maps with different values for a key must not be equal", mapA.equals(mapB));
        mapB.put("two", 2); // restore original value

        // Different key set (missing key)
        mapB.remove("nullKey");
        assertFalse("Maps missing a key must not be equal", mapA.equals(mapB));
        mapB.put("nullKey", null); // restore

        // Comparison with a non‑Map object
        Object notAMap = "I am not a map";
        assertFalse("Map should not be equal to a non‑Map object", mapA.equals(notAMap));

        // Comparison with a plain Map implementation having same entries
        Map<String, Integer> plainMap = new java.util.HashMap<>();
        plainMap.put("one", 1);
        plainMap.put("two", 2);
        plainMap.put("nullKey", null);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a regular Map with same entries", mapA.equals(plainMap));
        assertTrue("Regular Map should be equal to AbstractConcurrentNullSafeMap with same entries", plainMap.equals(mapA));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#equals(Object)}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SUTest {

    /**
     * Verifies the contract of {@code AbstractConcurrentNullSafeMap.equals(Object)}:
     * <ul>
     *   <li>reflexive – a map equals itself</li>
     *   <li>symmetrical – two maps with identical contents are equal</li>
     *   <li>handles {@code null} and non‑map objects correctly</li>
     *   <li>detects differences in size or entry values</li>
     * </ul>
     */
    @Test
    public void testEquals() {
        // Create two concrete instances of the abstract class using a backing ConcurrentHashMap.
        AbstractConcurrentNullSafeMap<String, Integer> mapA = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        AbstractConcurrentNullSafeMap<String, Integer> mapB = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};

        // Populate both maps with identical entries, including a null value.
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("nullValue", null);

        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("nullValue", null);

        // Reflexive
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Symmetrical – same contents
        assertTrue("Maps with identical entries should be equal", mapA.equals(mapB));
        assertTrue("Symmetry: second map should also equal first", mapB.equals(mapA));

        // Different size – add an extra entry to mapB
        mapB.put("extra", 99);
        assertFalse("Maps with different sizes should not be equal", mapA.equals(mapB));
        assertFalse("Symmetry with different sizes", mapB.equals(mapA));

        // Restore size but change a value
        mapB.remove("extra");
        mapB.put("two", 22);
        assertFalse("Maps with differing entry values should not be equal", mapA.equals(mapB));
        assertFalse("Symmetry with differing entry values", mapB.equals(mapA));

        // Null handling
        assertFalse("Map should not be equal to null", mapA.equals(null));

        // Different type handling
        Object notAMap = new Object();
        assertFalse("Map should not be equal to an object of another type", mapA.equals(notAMap));

        // Verify that a standard java.util.HashMap with the same entries is considered equal
        Map<String, Integer> hashMap = new java.util.HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        hashMap.put("nullValue", null);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a regular Map with same entries", mapA.equals(hashMap));
        assertTrue("Regular Map should be equal to AbstractConcurrentNullSafeMap with same entries", hashMap.equals(mapA));
    }
}

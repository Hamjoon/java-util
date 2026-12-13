package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code equals(Object)} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_equals_25_SUTest {

    /**
     * Verifies that {@code AbstractConcurrentNullSafeMap#equals(Object)} behaves like a normal
     * {@link java.util.Map} implementation while also handling null values safely.
     *
     * The test covers:
     * <ul>
     *   <li>reflexivity</li>
     *   <li>symmetry with another map of the same concrete type</li>
     *   <li>inequality when the contents differ</li>
     *   <li>inequality when compared with {@code null} or a non‑map object</li>
     * </ul>
     */
    @Test
    public void testEquals() {
        // Create two maps with identical content, including a null value.
        AbstractConcurrentNullSafeMap<String, Integer> mapA = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        mapA.put("one", 1);
        mapA.put("two", 2);
        mapA.put("nullValue", null);

        AbstractConcurrentNullSafeMap<String, Integer> mapB = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        mapB.put("one", 1);
        mapB.put("two", 2);
        mapB.put("nullValue", null);

        // Reflexivity
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Symmetry / equality with another map having the same entries
        assertTrue("Maps with identical entries should be equal", mapA.equals(mapB));
        assertTrue("Equality should be symmetric", mapB.equals(mapA));

        // Inequality when a value differs
        AbstractConcurrentNullSafeMap<String, Integer> mapC = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        mapC.put("one", 1);
        mapC.put("two", 99);               // different value
        mapC.put("nullValue", null);
        assertFalse("Maps with different values must not be equal", mapA.equals(mapC));

        // Inequality when a key is missing
        AbstractConcurrentNullSafeMap<String, Integer> mapD = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {};
        mapD.put("one", 1);
        mapD.put("two", 2);
        // "nullValue" key omitted
        assertFalse("Maps with missing keys must not be equal", mapA.equals(mapD));

        // Comparison with null
        assertFalse("Map must not be equal to null", mapA.equals(null));

        // Comparison with a non‑Map object
        Object notAMap = "I am not a map";
        assertFalse("Map must not be equal to an object of a different type", mapA.equals(notAMap));

        // Ensure that a standard HashMap with the same entries is considered equal
        Map<String, Integer> hashMap = new java.util.HashMap<>();
        hashMap.put("one", 1);
        hashMap.put("two", 2);
        hashMap.put("nullValue", null);
        assertTrue("AbstractConcurrentNullSafeMap should be equal to a regular Map with same entries", mapA.equals(hashMap));
        assertTrue("Regular Map should be equal to AbstractConcurrentNullSafeMap with same entries", hashMap.equals(mapA));
    }
}

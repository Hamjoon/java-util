package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_equals_25_SDTest {

    @Test
    public void testEquals() {
        // Create two independent maps with identical contents
        AbstractConcurrentNullSafeMap<String, Integer> mapA = new AbstractConcurrentNullSafeMap<String, Integer>() {
            @Override
            protected ConcurrentHashMap<String, Integer> newMap() {
                return new ConcurrentHashMap<>();
            }
        };
        AbstractConcurrentNullSafeMap<String, Integer> mapB = new AbstractConcurrentNullSafeMap<String, Integer>() {
            @Override
            protected ConcurrentHashMap<String, Integer> newMap() {
                return new ConcurrentHashMap<>();
            }
        };

        mapA.put("one", 1);
        mapA.put("two", 2);
        mapB.put("one", 1);
        mapB.put("two", 2);

        // Reflexive
        assertTrue("Map should be equal to itself", mapA.equals(mapA));

        // Symmetric and content‑based equality
        assertTrue("Maps with same entries must be equal", mapA.equals(mapB));
        assertTrue("Equality must be symmetric", mapB.equals(mapA));

        // Different content – should not be equal
        mapB.put("three", 3);
        assertFalse("Maps with different entries must not be equal", mapA.equals(mapB));

        // Comparison with null – must be false
        assertFalse("Map must not be equal to null", mapA.equals(null));

        // Comparison with an unrelated type – must be false
        assertFalse("Map must not be equal to an object of another class", mapA.equals("some string"));
    }
}

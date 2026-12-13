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

    /**
     * Verifies the contract of {@code AbstractConcurrentNullSafeMap.equals(Object)}:
     * <ul>
     *   <li>reflexive – a map equals itself</li>
     *   <li>symmetrical – two maps with identical entries are equal</li>
     *   <li>inequality when sizes differ</li>
     *   <li>inequality when a key is missing or a value differs</li>
     *   <li>correct handling of {@code null} keys/values</li>
     *   <li>returns {@code false} when compared with a non‑map object</li>
     * </ul>
     */
    @Test
    public void testEquals() {
        // Create two independent concrete instances of the abstract class
        AbstractConcurrentNullSafeMap<String, Integer> map1 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<Object, Object>()) {};
        AbstractConcurrentNullSafeMap<String, Integer> map2 =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<Object, Object>()) {};

        // Reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Initially both are empty → equal
        assertTrue("Two empty maps should be equal", map1.equals(map2));
        assertTrue("Symmetry check on empty maps", map2.equals(map1));

        // Populate both maps with identical entries
        map1.put("one", 1);
        map1.put("two", 2);
        map2.put("one", 1);
        map2.put("two", 2);
        assertTrue("Maps with identical key/value pairs must be equal", map1.equals(map2));
        assertTrue("Symmetry with identical content", map2.equals(map1));

        // Different size → not equal
        map2.put("three", 3);
        assertFalse("Maps of different sizes must not be equal", map1.equals(map2));
        assertFalse("Symmetry with different sizes", map2.equals(map1));

        // Remove extra entry to restore same size but change a value
        map2.remove("three");
        map2.put("two", 99);
        assertFalse("Maps with same keys but different values must not be equal", map1.equals(map2));
        assertFalse("Symmetry with differing values", map2.equals(map1));

        // Test handling of null keys and null values
        map1.clear();
        map2.clear();
        map1.put(null, null);
        map2.put(null, null);
        assertTrue("Maps containing a null key and null value should be equal", map1.equals(map2));

        map2.put("x", 10);
        assertFalse("Maps differing by an extra entry (even with nulls present) must not be equal", map1.equals(map2));

        // Compare with a non‑map object
        Object notAMap = "I am not a map";
        assertFalse("Equals must return false when compared with a non‑Map object", map1.equals(notAMap));
    }
}

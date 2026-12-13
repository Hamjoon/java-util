package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the protected {@code getNewMap(int)} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactMap_getNewMap_23_STest {

    /** Simple subclass that makes the protected method accessible for testing. */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        public Map<K, V> callGetNewMap(int size) {
            return super.getNewMap(size);
        }
    }

    @Test
    public void testGetNewMap() {
        ExposedCompactMap<String, Integer> mapWrapper = new ExposedCompactMap<>();

        // 1. Verify that a non‑negative size returns a usable, empty map.
        Map<String, Integer> map = mapWrapper.callGetNewMap(10);
        assertNotNull("Returned map must not be null", map);
        assertTrue("Returned map should be initially empty", map.isEmpty());

        // The map must be mutable – we can put and retrieve a value.
        map.put("one", 1);
        assertEquals("Map should contain the inserted entry", Integer.valueOf(1), map.get("one"));
        assertEquals("Map size should be 1 after insertion", 1, map.size());

        // 2. Verify that zero size also yields a usable map.
        Map<String, Integer> zeroMap = mapWrapper.callGetNewMap(0);
        assertNotNull("Zero‑size map must not be null", zeroMap);
        assertTrue("Zero‑size map should be empty", zeroMap.isEmpty());

        // 3. Verify that a negative size does not cause an exception and still returns a usable map.
        Map<String, Integer> negativeMap = mapWrapper.callGetNewMap(-5);
        assertNotNull("Negative‑size map must not be null", negativeMap);
        assertTrue("Negative‑size map should be empty", negativeMap.isEmpty());

        // Mutability check for the negative‑size map as well.
        negativeMap.put("neg", -1);
        assertEquals("Negative‑size map should store entries", Integer.valueOf(-1), negativeMap.get("neg"));
    }
}

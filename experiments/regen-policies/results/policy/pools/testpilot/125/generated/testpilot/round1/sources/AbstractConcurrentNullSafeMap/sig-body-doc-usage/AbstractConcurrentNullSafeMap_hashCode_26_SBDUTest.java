package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_hashCode_26_SBDUTest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that uses a plain {@link ConcurrentHashMap} as the backing store.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        public TestMap() {
            super();
        }

        @Override
        protected ConcurrentMap<Object, Object> newMap() {
            return new ConcurrentHashMap<>();
        }
    }

    @Test
    public void testHashCode() {
        // Empty map should have hash code 0
        TestMap empty = new TestMap();
        assertEquals("Empty map hashCode should be 0", 0, empty.hashCode());

        // Populate map with a mixture of null and non‑null keys/values
        TestMap map = new TestMap();
        map.put("a", "alpha");          // both non‑null
        map.put(null, "nullKey");       // null key
        map.put("b", null);             // null value
        map.put(null, null);            // null key & null value (overwrites previous null key entry)

        // Compute expected hash code using the contract defined in AbstractConcurrentNullSafeMap
        int expected = 0;
        for (Map.Entry<Object, Object> e : map.entrySet()) {
            Object k = e.getKey();
            Object v = e.getValue();
            int keyHash   = (k == null) ? 0 : k.hashCode();
            int valueHash = (v == null) ? 0 : v.hashCode();
            expected += keyHash ^ valueHash;
        }
        assertEquals("Hash code should match manual calculation", expected, map.hashCode());

        // Create a second map with the same entries inserted in a different order
        TestMap map2 = new TestMap();
        map2.put("b", null);
        map2.put(null, null);
        map2.put(null, "nullKey"); // this overwrites the previous null key entry to match map
        map2.put("a", "alpha");

        // Both maps now contain identical entry sets, therefore hash codes must be equal
        assertEquals("Maps with identical entries must have identical hashCode", map.hashCode(), map2.hashCode());
    }
}

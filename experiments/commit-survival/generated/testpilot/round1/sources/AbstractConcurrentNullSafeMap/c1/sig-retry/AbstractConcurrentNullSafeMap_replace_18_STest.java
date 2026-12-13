package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#replace(Object, Object)}.
 */
public class AbstractConcurrentNullSafeMap_replace_18_STest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that forwards all operations to an internal {@link ConcurrentHashMap}.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        @SuppressWarnings("unchecked")
        public TestMap() {
            // AbstractConcurrentNullSafeMap expects a ConcurrentMap<Object,Object>.
            // The cast is safe for the purposes of this test because the map is only
            // accessed through the type‑safe wrapper provided by AbstractConcurrentNullSafeMap.
            super((ConcurrentMap<Object, Object>) new ConcurrentHashMap<String, Integer>());
        }
    }

    @Test
    public void testReplace() {
        TestMap map = new TestMap();

        // put an initial entry
        map.put("key1", 10);

        // replace existing key – should return the old value and update the map
        Integer oldValue = map.replace("key1", 20);
        assertEquals("replace should return the previous value for an existing key",
                     Integer.valueOf(10), oldValue);
        assertEquals("map should contain the new value after replace",
                     Integer.valueOf(20), map.get("key1"));

        // replace a non‑existent key – should return null and leave the map unchanged
        Integer missingOld = map.replace("missing", 30);
        assertNull("replace should return null when the key is not present", missingOld);
        assertNull("map should not contain a value for the missing key after replace",
                   map.get("missing"));
    }
}

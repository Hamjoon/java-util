package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class AbstractConcurrentNullSafeMap_isEmpty_6_SBUTest {

    @Test
    public void testIsEmpty() {
        // The abstract class requires a backing ConcurrentMap in its constructor.
        // We provide a simple ConcurrentHashMap and cast it to the raw type expected
        // by the constructor (the constructor signature is ConcurrentMap<Object,Object>).
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>((ConcurrentMap) new ConcurrentHashMap<>()) {};

        // Initially the map should be empty.
        assertTrue("Map should be empty right after construction", map.isEmpty());

        // After adding an entry the map must report non‑empty.
        map.put("key", 42);
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // Clearing the map brings it back to the empty state.
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;

import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_isEmpty_6_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a concrete instance of the abstract class using an anonymous subclass,
        // supplying a backing ConcurrentMap required by the constructor.
        AbstractConcurrentNullSafeMap<Object, Object> map = new AbstractConcurrentNullSafeMap<Object, Object>(new ConcurrentHashMap<>()) {
            // No additional behaviour required for the test.
        };

        // 1. The freshly created map must be empty.
        assertTrue("Map should be empty immediately after construction", map.isEmpty());

        // 2. After inserting a non‑null entry, isEmpty() must return false.
        map.put("key", "value");
        assertFalse("Map should not be empty after adding an entry", map.isEmpty());

        // 3. Removing the entry restores the empty state.
        map.remove("key");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());

        // 4. The map also supports a null key; after adding it, isEmpty() must be false.
        map.put(null, "nullValue");
        assertFalse("Map should not be empty after adding a null key entry", map.isEmpty());

        // 5. Removing the null key entry returns the map to the empty state.
        map.remove(null);
        assertTrue("Map should be empty after removing the null key entry", map.isEmpty());
    }
}

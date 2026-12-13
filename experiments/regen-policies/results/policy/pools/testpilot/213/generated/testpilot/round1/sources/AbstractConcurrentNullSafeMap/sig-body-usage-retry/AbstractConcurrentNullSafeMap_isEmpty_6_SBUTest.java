package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@link AbstractConcurrentNullSafeMap#isEmpty()} implementation.
 */
public class AbstractConcurrentNullSafeMap_isEmpty_6_SBUTest {

    @Test
    public void testIsEmpty() throws Exception {
        // Create an anonymous concrete instance of the abstract class.
        // The abstract class requires a ConcurrentMap to be supplied via its constructor.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<String, Integer>()) {
            // No additional behaviour required for this test.
        };

        // The abstract class stores its data in a private field named "internalMap".
        // Use reflection to inject a fresh ConcurrentMap so that normal map operations work.
        // (The constructor already set a map, but we replace it with a clean one for clarity.)
        Field internalField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalField.setAccessible(true);
        ConcurrentMap<String, Integer> internal = new ConcurrentHashMap<>();
        internalField.set(map, internal);

        // 1. The map should be empty right after construction.
        assertTrue("Map should be empty initially", map.isEmpty());

        // 2. After adding an entry, isEmpty() must return false.
        map.put("one", 1);
        assertFalse("Map should not be empty after a put()", map.isEmpty());

        // 3. Removing the entry (or clearing the map) brings it back to the empty state.
        map.clear();
        assertTrue("Map should be empty after clear()", map.isEmpty());

        // 4. Adding and then removing a different entry also results in an empty map.
        map.put("two", 2);
        map.remove("two");
        assertTrue("Map should be empty after removing the only entry", map.isEmpty());
    }
}

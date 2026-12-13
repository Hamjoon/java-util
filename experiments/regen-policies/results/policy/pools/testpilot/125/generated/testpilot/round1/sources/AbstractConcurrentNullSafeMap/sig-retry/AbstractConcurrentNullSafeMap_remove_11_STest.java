package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#remove(Object)}.
 */
public class AbstractConcurrentNullSafeMap_remove_11_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testRemove() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // The constructor of AbstractConcurrentNullSafeMap expects a raw ConcurrentMap,
        // so we cast the generic ConcurrentHashMap to the raw type.
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>((ConcurrentMap) new ConcurrentHashMap<String, Integer>()) {
                    // No additional behaviour required for this test.
                };

        // Populate the map.
        map.put("one", 1);
        map.put("two", 2);

        // Removing an existing key should return the previous value.
        Integer removed = map.remove("one");
        assertEquals(Integer.valueOf(1), removed);
        assertFalse("Key \"one\" should have been removed", map.containsKey("one"));

        // Removing a non‑existent key should return null.
        assertNull("Removing a missing key must return null", map.remove("missing"));

        // The map should still contain the other entry.
        assertTrue("Key \"two\" must still be present", map.containsKey("two"));
        assertEquals(Integer.valueOf(2), map.get("two"));

        // Null keys are not allowed – the implementation must throw NPE.
        try {
            map.remove(null);
            fail("Expected NullPointerException when removing a null key");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}

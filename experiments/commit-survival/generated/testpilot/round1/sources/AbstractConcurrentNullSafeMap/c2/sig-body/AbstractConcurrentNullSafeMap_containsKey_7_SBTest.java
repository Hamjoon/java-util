package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#containsKey(Object)}.
 */
public class AbstractConcurrentNullSafeMap_containsKey_7_SBTest {

    /**
     * Verifies that {@code containsKey} correctly reports presence of keys,
     * including a {@code null} key which is masked internally.
     */
    @Test
    public void testContainsKey() {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            // The abstract class uses an internal map; we initialise it here.
            {
                // The protected field 'internalMap' is available in the abstract class.
                // Initialise it with a real concurrent map.
                this.internalMap = new ConcurrentHashMap<>();
            }
        };

        // Initially the map is empty – containsKey must return false for any key.
        assertFalse("Empty map should not contain any key", map.containsKey("any"));
        assertFalse("Empty map should not contain null key", map.containsKey(null));

        // Put a non‑null key/value pair and verify presence.
        map.put("alpha", 1);
        assertTrue("Map should contain key \"alpha\" after insertion", map.containsKey("alpha"));
        assertFalse("Map should not contain unrelated key \"beta\"", map.containsKey("beta"));

        // Put a null key/value pair and verify that null is correctly masked and detected.
        map.put(null, 99);
        assertTrue("Map should contain null key after insertion", map.containsKey(null));

        // Remove the non‑null key and verify that it is no longer reported.
        map.remove("alpha");
        assertFalse("Map should not contain key \"alpha\" after removal", map.containsKey("alpha"));

        // Remove the null key and verify that it is no longer reported.
        map.remove(null);
        assertFalse("Map should not contain null key after removal", map.containsKey(null));
    }
}

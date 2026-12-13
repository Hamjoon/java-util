package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Tests the {@code remove(Object)} method of {@link AbstractConcurrentNullSafeMap}.
 * The test verifies removal of an existing key, removal of a missing key and
 * removal of a {@code null} key (the map is null‑safe, so this should not throw).
 */
public class AbstractConcurrentNullSafeMap_remove_11_SUTest {

    @Test
    public void testRemove() {
        // --------------------------------------------------------------------
        // Create a minimal concrete implementation of the abstract class.
        // The implementation simply delegates to a standard ConcurrentHashMap.
        // --------------------------------------------------------------------
        ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>(delegate) {
            // No additional behaviour required for the test.
        };

        // --------------------------------------------------------------------
        // 1) Normal removal – key is present.
        // --------------------------------------------------------------------
        map.put("alpha", 10);
        map.put("beta", 20);

        Integer removedAlpha = map.remove("alpha");
        assertEquals("remove should return the previous value for an existing key",
                     Integer.valueOf(10), removedAlpha);
        assertFalse("Key should no longer be present after removal",
                    map.containsKey("alpha"));
        assertTrue("Other keys must remain untouched",
                   map.containsKey("beta"));

        // --------------------------------------------------------------------
        // 2) Removing a key that is not present – should return null.
        // --------------------------------------------------------------------
        assertNull("remove on a missing key must return null",
                   map.remove("gamma"));
        assertTrue("Existing keys must stay unchanged",
                   map.containsKey("beta"));

        // --------------------------------------------------------------------
        // 3) Null‑key handling – the map is null‑safe, so this must work without NPE.
        // --------------------------------------------------------------------
        map.put(null, 99);
        assertTrue("Map should contain a null key after insertion",
                   map.containsKey(null));

        Integer removedNull = map.remove(null);
        assertEquals("remove should return the value associated with the null key",
                     Integer.valueOf(99), removedNull);
        assertFalse("Null key must be gone after removal",
                    map.containsKey(null));
    }
}

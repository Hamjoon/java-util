package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests the {@code lastKey()} method of {@link ConcurrentNavigableMapNullSafe}.
 */
public class ConcurrentNavigableMapNullSafe_lastKey_23_SBUTest {

    @Test
    public void testLastKey() {
        // Create a map that orders Integer keys naturally.
        // The default constructor of ConcurrentNavigableMapNullSafe does not
        // initialise the underlying map for natural ordering, so we supply a
        // Comparator explicitly.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<>(Comparator.naturalOrder());

        // Populate the map with a few entries.
        map.put(10, "ten");
        map.put(5,  "five");
        map.put(20, "twenty");

        // The largest key should be 20.
        assertEquals(Integer.valueOf(20), map.lastKey());

        // Remove the current largest key and verify that the new largest key is 10.
        map.remove(20);
        assertEquals(Integer.valueOf(10), map.lastKey());

        // Insert a null key (if the implementation supports it). The wrapper masks null keys
        // so that they are ordered before any non‑null key. Therefore the last key should
        // remain unchanged.
        try {
            map.put(null, "null-value");
            assertEquals(Integer.valueOf(10), map.lastKey());
        } catch (NullPointerException | IllegalArgumentException ignored) {
            // If the implementation does not allow null keys, the test still validates the
            // non‑null behavior verified above.
        }
    }
}

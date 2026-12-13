package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollFirstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_STest {

    @Test
    public void testPollFirstEntry() {
        // ------------------------------------------------------------
        // 1. Verify that pollFirstEntry returns the first entry and removes it.
        // ------------------------------------------------------------
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        underlying.put(2, "b");
        underlying.put(1, "a");               // first (lowest) key

        // The class under test is expected to have a public constructor that
        // accepts a ConcurrentNavigableMap.  If the actual API differs, adjust
        // the instantiation accordingly.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        Map.Entry<Integer, String> first = safe.pollFirstEntry();

        assertNotNull("pollFirstEntry should return the first entry when map is non‑empty", first);
        assertEquals("The key of the first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("The value of the first entry should be \"a\"", "a", first.getValue());

        // The entry must have been removed from the underlying map.
        assertFalse("Underlying map should no longer contain the removed key",
                underlying.containsKey(1));

        // ------------------------------------------------------------
        // 2. Verify that subsequent calls continue to remove entries in order.
        // ------------------------------------------------------------
        Map.Entry<Integer, String> second = safe.pollFirstEntry();
        assertNotNull(second);
        assertEquals(Integer.valueOf(2), second.getKey());
        assertEquals("b", second.getValue());
        assertFalse(underlying.containsKey(2));

        // ------------------------------------------------------------
        // 3. Verify that when the map is empty, pollFirstEntry returns null.
        // ------------------------------------------------------------
        assertNull("pollFirstEntry should return null when the map is empty", safe.pollFirstEntry());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SBUTest {

    @Test
    public void testHigherEntry() {
        // Create a map and populate it with a few entries.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");

        // 1) Normal case – key has a higher entry.
        Map.Entry<Integer, String> higher = map.higherEntry(2);
        assertNotNull("higherEntry(2) should not be null", higher);
        assertEquals("higherEntry(2) should have key 3", Integer.valueOf(3), higher.getKey());
        assertEquals("higherEntry(2) should have value \"three\"", "three", higher.getValue());

        // 2) Edge case – key is the greatest element, expect null.
        assertNull("higherEntry(3) should be null because 3 is the greatest key", map.higherEntry(3));

        // 3) Null‑key handling – the implementation masks null keys so that they are
        //    considered less than any non‑null key. Therefore higherEntry(null) should
        //    return the first (lowest) entry in the map.
        Map.Entry<Integer, String> higherFromNull = map.higherEntry(null);
        assertNotNull("higherEntry(null) should not be null", higherFromNull);
        assertEquals("higherEntry(null) should return the lowest key (1)", Integer.valueOf(1), higherFromNull.getKey());
        assertEquals("higherEntry(null) should return the correct value for key 1", "one", higherFromNull.getValue());
    }
}

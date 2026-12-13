package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_headMap_5_STest {

    @Test
    public void testHeadMap() {
        // Set up a simple underlying map with a known ordering
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Wrap it with the null‑safe implementation
        // Explicit generic arguments are required for the constructor call
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // Exclusive upper bound: keys strictly less than 2
        ConcurrentNavigableMap<Integer, String> exclusive = safe.headMap(2, false);
        assertEquals("Exclusive headMap should contain exactly one entry", 1, exclusive.size());
        assertTrue("Key 1 must be present", exclusive.containsKey(1));
        assertFalse("Key 2 must not be present", exclusive.containsKey(2));

        // Inclusive upper bound: keys less than or equal to 2
        ConcurrentNavigableMap<Integer, String> inclusive = safe.headMap(2, true);
        assertEquals("Inclusive headMap should contain two entries", 2, inclusive.size());
        assertTrue("Key 1 must be present", inclusive.containsKey(1));
        assertTrue("Key 2 must be present", inclusive.containsKey(2));

        // Null toKey – the method is defined as null‑safe, so it should return an empty map
        ConcurrentNavigableMap<Integer, String> nullKeyMap = safe.headMap(null, true);
        assertNotNull("Result for null toKey must not be null", nullKeyMap);
        assertTrue("Result for null toKey must be empty", nullKeyMap.isEmpty());
    }
}

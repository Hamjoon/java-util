package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_tailMap_6_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testTailMap() {
        // Set up a simple navigable map with a known ordering
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "a");
        base.put(2, "b");
        base.put(3, "c");

        // Wrap it with the null‑safe implementation (the wrapper is not generic in the library,
        // so we use a raw type and suppress the unchecked warning)
        ConcurrentNavigableMapNullSafe safe = new ConcurrentNavigableMapNullSafe(base);

        // 1. Inclusive tailMap – should contain the key itself and all greater keys
        Map<Integer, String> inclusive = safe.tailMap(2, true);
        assertEquals("Inclusive tailMap should contain two entries", 2, inclusive.size());
        assertTrue("Inclusive tailMap should contain key 2", inclusive.containsKey(2));
        assertTrue("Inclusive tailMap should contain key 3", inclusive.containsKey(3));
        assertEquals("Value for key 2 should be 'b'", "b", inclusive.get(2));
        assertEquals("Value for key 3 should be 'c'", "c", inclusive.get(3));

        // 2. Exclusive tailMap – should contain only keys greater than the supplied key
        Map<Integer, String> exclusive = safe.tailMap(2, false);
        assertEquals("Exclusive tailMap should contain one entry", 1, exclusive.size());
        assertFalse("Exclusive tailMap should not contain key 2", exclusive.containsKey(2));
        assertTrue("Exclusive tailMap should contain key 3", exclusive.containsKey(3));
        assertEquals("Value for key 3 should be 'c'", "c", exclusive.get(3));

        // 3. Null key – the null‑safe wrapper should return an empty map rather than throwing NPE
        Map<Integer, String> nullKeyMap = safe.tailMap(null, true);
        assertTrue("tailMap with null key should be empty", nullKeyMap.isEmpty());
    }
}

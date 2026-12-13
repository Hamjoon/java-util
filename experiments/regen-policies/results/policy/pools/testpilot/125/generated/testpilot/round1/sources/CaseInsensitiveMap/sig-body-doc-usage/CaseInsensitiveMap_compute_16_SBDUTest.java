package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_compute_16_SBDUTest {

    @Test
    public void testCompute() {
        // Create a case‑insensitive map and populate it with a mixed‑case key
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("Foo", 1);

        // 1. Verify that compute works case‑insensitively and that the BiFunction receives the original key
        final String[] keySeenByFunction = new String[1];
        Integer newValue = map.compute("fOO", (k, v) -> {
            keySeenByFunction[0] = k;          // capture the key passed to the function
            return v + 1;                      // increment the existing value
        });
        assertEquals("Original key should be passed unchanged to the remapping function",
                "fOO", keySeenByFunction[0]);
        assertEquals(Integer.valueOf(2), newValue);
        // The map must now contain the updated value and be reachable with any case variation
        assertEquals(Integer.valueOf(2), map.get("FOO"));
        assertEquals(Integer.valueOf(2), map.get("foo"));
        assertEquals(Integer.valueOf(2), map.get("FoO"));

        // 2. Compute on a previously absent key – the function should receive null as the old value
        final String[] absentKeySeen = new String[1];
        final Integer[] absentOldValueSeen = new Integer[1];
        Integer created = map.compute("Bar", (k, v) -> {
            absentKeySeen[0] = k;
            absentOldValueSeen[0] = v;
            return 10;
        });
        assertEquals("Bar", absentKeySeen[0]);
        assertNull("Old value should be null for absent key", absentOldValueSeen[0]);
        assertEquals(Integer.valueOf(10), created);
        assertEquals(Integer.valueOf(10), map.get("bar"));
        assertEquals(Integer.valueOf(10), map.get("BAR"));

        // 3. Returning null from the remapping function must remove the entry (case‑insensitively)
        map.put("Baz", 5);
        Integer removed = map.compute("bAz", (k, v) -> null);
        assertNull("Compute should return null when the remapping function returns null", removed);
        assertFalse("Key should be removed irrespective of case", map.containsKey("BAZ"));
        assertFalse("Key should be removed irrespective of case", map.containsKey("baz"));
    }
}

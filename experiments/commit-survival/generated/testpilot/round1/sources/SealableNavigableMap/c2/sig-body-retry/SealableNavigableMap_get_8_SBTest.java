package com.cedarsoftware.util;

import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;

public class SealableNavigableMap_get_8_SBTest {

    @Test
    public void testGet() {
        // Create a SealableNavigableMap with a natural order comparator and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>(Comparator.naturalOrder());
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Verify that get returns the correct values for existing keys
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("beta"));
        assertEquals(Integer.valueOf(30), map.get("gamma"));

        // Verify that get returns null for a missing key
        assertNull(map.get("delta"));

        // Seal the map and ensure get still works (seal should not affect read‑only operations)
        map.seal();
        assertEquals(Integer.valueOf(10), map.get("alpha"));
        assertEquals(Integer.valueOf(20), map.get("beta"));
        assertEquals(Integer.valueOf(30), map.get("gamma"));
        assertNull(map.get("epsilon"));
    }
}

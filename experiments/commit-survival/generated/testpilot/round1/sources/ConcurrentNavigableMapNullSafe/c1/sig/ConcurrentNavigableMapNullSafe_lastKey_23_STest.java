package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_STest {

    @Test
    public void testLastKey() {
        // Create an empty map and verify that lastKey() returns null (null‑safe behavior)
        ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        assertNull("lastKey() should return null for an empty map", emptyMap.lastKey());

        // Populate the map with several keys in non‑sorted order
        emptyMap.put("alpha", 1);
        emptyMap.put("gamma", 3);
        emptyMap.put("beta", 2);

        // The natural ordering of String keys makes "gamma" the highest key
        assertEquals("lastKey() should return the highest key according to natural ordering",
                     "gamma", emptyMap.lastKey());

        // Remove the highest key and verify that the new lastKey() updates correctly
        emptyMap.remove("gamma");
        assertEquals("After removing the previous highest key, lastKey() should update",
                     "beta", emptyMap.lastKey());

        // Clear the map again and ensure null is returned once more
        emptyMap.clear();
        assertNull("lastKey() should return null after the map is cleared", emptyMap.lastKey());
    }
}

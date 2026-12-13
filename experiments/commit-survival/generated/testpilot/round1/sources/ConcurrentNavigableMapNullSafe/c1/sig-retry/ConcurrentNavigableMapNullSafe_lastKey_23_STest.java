package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_STest {

    @Test
    public void testLastKey() {
        // Create an empty map and verify that lastKey() throws NoSuchElementException
        // (the underlying ConcurrentSkipListMap behaves this way)
        ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        try {
            emptyMap.lastKey();
            fail("lastKey() should throw NoSuchElementException for an empty map");
        } catch (java.util.NoSuchElementException ignored) {
            // expected
        }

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

        // Clear the map again and ensure NoSuchElementException is thrown once more
        emptyMap.clear();
        try {
            emptyMap.lastKey();
            fail("lastKey() should throw NoSuchElementException after the map is cleared");
        } catch (java.util.NoSuchElementException ignored) {
            // expected
        }
    }
}

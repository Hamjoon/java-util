package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastKey_23_SBTest {

    @Test
    public void testLastKey() {
        // Scenario 1: map contains a null key and several non‑null keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 1);          // masked null key
        map.put("alpha", 2);
        map.put("omega", 3);
        map.put("beta", 4);

        // The implementation treats the masked null key as the highest key,
        // therefore lastKey() should return null when a null key is present.
        assertNull("When a null key is present, lastKey() should return null", map.lastKey());

        // Scenario 2: map contains only a null key.
        ConcurrentNavigableMapNullSafe<String, Integer> mapOnlyNull = new ConcurrentNavigableMapNullSafe<>();
        mapOnlyNull.put(null, 99);

        // With only the masked null present, lastKey() must unmask it and return null.
        assertNull(mapOnlyNull.lastKey());

        // Scenario 3: map is empty – lastKey() should throw NoSuchElementException.
        ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        try {
            emptyMap.lastKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (java.util.NoSuchElementException expected) {
            // expected exception
        }
    }
}

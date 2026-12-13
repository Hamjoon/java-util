package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NoSuchElementException;

public class ConcurrentNavigableMapNullSafe_lastKey_23_SUTest {

    @Test
    public void testLastKey() {
        // ----- non‑empty map case -----
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(2, "two");

        // Explicitly specify the generic arguments for the constructor
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);
        // The largest key should be 3
        assertEquals(Integer.valueOf(3), map.lastKey());

        // ----- empty map case -----
        ConcurrentSkipListMap<Integer, String> emptyBacking = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(emptyBacking);
        try {
            emptyMap.lastKey();
            fail("Expected NoSuchElementException when calling lastKey() on an empty map");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}

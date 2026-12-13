package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_STest {

    @Test
    public void testFirstEntry() {
        // Populate a non‑empty map
        ConcurrentNavigableMap<String, Integer> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put("b", 2);
        backingMap.put("a", 1); // should be the first entry (natural ordering)
        backingMap.put("c", 3);

        ConcurrentNavigableMapNullSafe<String, Integer> safeMap = new ConcurrentNavigableMapNullSafe<>(backingMap);

        Map.Entry<String, Integer> first = safeMap.firstEntry();

        // Verify that the first entry is present and correct
        assertNotNull("firstEntry() should not return null for a non‑empty map", first);
        assertEquals("The key of the first entry should be the smallest according to natural ordering", "a", first.getKey());
        assertEquals("The value of the first entry should match the inserted value", Integer.valueOf(1), first.getValue());

        // Verify behavior on an empty map
        ConcurrentNavigableMap<String, Integer> emptyBacking = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> emptySafe = new ConcurrentNavigableMapNullSafe<>(emptyBacking);

        assertNull("firstEntry() should return null for an empty map", emptySafe.firstEntry());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map.Entry;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBTest {

    @Test
    public void testFirstEntry() {
        // ----- scenario 1: map with entries -----
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(2, "b");
        backingMap.put(1, "a");   // this should become the first entry
        backingMap.put(3, "c");

        // wrap the backing map with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // invoke the method under test
        Entry<Integer, String> first = safeMap.firstEntry();

        // verify that the returned entry is the expected one
        assertNotNull("firstEntry() should not return null when the map is non‑empty", first);
        assertEquals("The key of the first entry should be the smallest key (1)",
                Integer.valueOf(1), first.getKey());
        assertEquals("The value of the first entry should match the inserted value",
                "a", first.getValue());

        // mutating the returned entry must affect the underlying map (standard Map.Entry contract)
        // Map.Entry does not have a remove() method; remove via the map itself.
        safeMap.remove(first.getKey());

        assertFalse("After removing the first entry, the backing map must no longer contain key 1",
                backingMap.containsKey(1));

        Entry<Integer, String> newFirst = safeMap.firstEntry();
        assertNotNull("After removal, a new first entry should exist", newFirst);
        assertEquals("safeMap.firstEntry() should now point to the next entry (key 2)",
                Integer.valueOf(2), newFirst.getKey());

        // ----- scenario 2: empty map -----
        ConcurrentSkipListMap<Integer, String> emptyBacking = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptySafeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(emptyBacking);

        assertNull("firstEntry() must return null for an empty map", emptySafeMap.firstEntry());
    }
}

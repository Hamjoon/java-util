package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map.Entry;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_STest {

    @Test
    public void testFirstEntry() {
        // Create an empty underlying map and wrap it
        ConcurrentNavigableMap<Integer, String> emptyMap = new ConcurrentSkipListMap<>();
        // Use the interface type for the wrapper to avoid generic‑type inference issues
        ConcurrentNavigableMap<Integer, String> emptySafe = new ConcurrentNavigableMapNullSafe<>(emptyMap);

        // firstEntry should return null for an empty map
        assertNull("firstEntry() on an empty map should be null", emptySafe.firstEntry());

        // Populate the underlying map with several entries (out of order)
        emptyMap.put(2, "b");
        emptyMap.put(1, "a");
        emptyMap.put(3, "c");

        // firstEntry should now return the entry with the smallest key (1)
        Entry<Integer, String> first = emptySafe.firstEntry();
        assertNotNull("firstEntry() should not be null after adding entries", first);
        assertEquals("The key of the first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("The value of the first entry should be \"a\"", "a", first.getValue());
    }
}

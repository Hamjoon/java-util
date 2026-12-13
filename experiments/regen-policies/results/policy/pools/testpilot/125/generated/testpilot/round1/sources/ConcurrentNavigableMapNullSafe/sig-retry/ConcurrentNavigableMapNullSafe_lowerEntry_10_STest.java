package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

public class ConcurrentNavigableMapNullSafe_lowerEntry_10_STest {

    @Test
    public void testLowerEntry() {
        // Prepare a backing map with a known ordering
        ConcurrentNavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Wrap it with the null‑safe implementation
        // Explicitly specify the generic type arguments to avoid diamond inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // 1. Exact match – lowerEntry(3) should give the entry for key 1
        Map.Entry<Integer, String> entry = safeMap.lowerEntry(3);
        assertNotNull("lowerEntry(3) should not be null", entry);
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());

        // 2. Non‑existent key – lowerEntry(2) should also give the entry for key 1
        entry = safeMap.lowerEntry(2);
        assertNotNull("lowerEntry(2) should not be null", entry);
        assertEquals(Integer.valueOf(1), entry.getKey());
        assertEquals("one", entry.getValue());

        // 3. Smallest key – lowerEntry(1) should be null because there is no lower key
        entry = safeMap.lowerEntry(1);
        assertNull("lowerEntry(1) should be null", entry);

        // 4. Null key – the method must be null‑safe and return null
        entry = safeMap.lowerEntry(null);
        assertNull("lowerEntry(null) should be null", entry);
    }
}

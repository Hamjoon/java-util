package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_higherEntry_16_SBTest {

    @Test
    public void testHigherEntry() {
        // Create the underlying map and wrap it with the null‑safe implementation
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic type arguments for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<String, Integer>(internal);

        // Populate the map with a few entries
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);

        // 1. Normal case – key that is not present but has a higher key in the map
        Map.Entry<String, Integer> entryForB = map.higherEntry("b");
        assertNotNull("higherEntry(\"b\") should return a non‑null entry", entryForB);
        assertEquals("c", entryForB.getKey());
        assertEquals(Integer.valueOf(3), entryForB.getValue());

        // 2. Null key – the wrapper treats null as the lowest possible key,
        //    so the first entry should be returned
        Map.Entry<String, Integer> entryForNull = map.higherEntry(null);
        assertNotNull("higherEntry(null) should return the first entry", entryForNull);
        assertEquals("a", entryForNull.getKey());
        assertEquals(Integer.valueOf(1), entryForNull.getValue());

        // 3. Key greater than any existing key – should return null
        assertNull("higherEntry(\"z\") should return null because no higher key exists",
                map.higherEntry("z"));
    }
}

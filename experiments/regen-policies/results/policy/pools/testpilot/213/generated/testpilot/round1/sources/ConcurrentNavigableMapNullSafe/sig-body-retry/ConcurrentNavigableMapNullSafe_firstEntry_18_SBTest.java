package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBTest {

    @Test
    public void testFirstEntry() {
        // Create an instance of the null‑safe map. The no‑arg constructor creates an
        // internal ConcurrentSkipListMap which is naturally ordered.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // 1. When the map is empty firstEntry() must return null.
        assertNull("firstEntry() should return null for an empty map", map.firstEntry());

        // 2. Populate the map with a few entries in non‑sorted order.
        map.put("beta", 2);
        map.put("alpha", 1);
        map.put("gamma", 3);

        // 3. Retrieve the first entry – it must be the entry with the smallest key ("alpha").
        Map.Entry<String, Integer> first = map.firstEntry();
        assertNotNull("firstEntry() should not be null after entries are added", first);
        assertEquals("The key of the first entry should be the lowest (lexicographically) key",
                     "alpha", first.getKey());
        assertEquals("The value of the first entry should match the inserted value",
                     Integer.valueOf(1), first.getValue());

        // 4. Verify that the returned entry reflects the map’s state.
        //    Instead of mutating the entry directly (which may be immutable),
        //    update the map via put() and ensure the entry’s key still points to the new value.
        map.put(first.getKey(), 42);
        assertEquals("Updating the map should reflect the new value for the first key",
                     Integer.valueOf(42), map.get("alpha"));
    }
}

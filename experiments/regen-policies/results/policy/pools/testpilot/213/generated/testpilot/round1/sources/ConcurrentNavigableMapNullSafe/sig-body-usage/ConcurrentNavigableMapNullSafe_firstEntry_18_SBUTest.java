package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_firstEntry_18_SBUTest {

    @Test
    public void testFirstEntry() {
        // 1. Verify behavior on an empty map – firstEntry should return null.
        ConcurrentNavigableMap<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<>();
        assertNull("firstEntry() on an empty map must return null", emptyMap.firstEntry());

        // 2. Populate the map with a null key, a null value and a normal entry.
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 100);      // null key is supported
        map.put("B", null);      // null value is supported
        map.put("A", 1);         // normal entry

        // 3. Retrieve the first entry – it should be the entry with the smallest
        //    non‑null key according to natural ordering ("A").
        Map.Entry<String, Integer> first = map.firstEntry();
        assertNotNull("firstEntry() should not be null when map has entries", first);
        assertEquals("The key of the first entry must be the smallest non‑null key", "A", first.getKey());
        assertEquals("The value of the first entry must match the inserted value", Integer.valueOf(1), first.getValue());

        // 4. Changing the value through the returned entry must affect the underlying map.
        first.setValue(42);
        assertEquals("Updating the entry's value must be reflected in the map", Integer.valueOf(42), map.get("A"));
    }
}

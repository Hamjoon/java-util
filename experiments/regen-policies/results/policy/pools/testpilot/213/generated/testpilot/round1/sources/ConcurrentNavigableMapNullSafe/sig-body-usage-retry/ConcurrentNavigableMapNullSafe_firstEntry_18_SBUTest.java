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

        // 4. The entry returned by firstEntry() is immutable (as per the current implementation).
        //    Verify that attempting to modify it throws UnsupportedOperationException.
        try {
            first.setValue(42);
            fail("Calling setValue on the entry returned by firstEntry() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }

        // 5. Updating the map via put() must be reflected when retrieving the entry again.
        map.put("A", 42);
        Map.Entry<String, Integer> updatedFirst = map.firstEntry();
        assertEquals("Updating the map via put() must be reflected in the entry", Integer.valueOf(42), updatedFirst.getValue());
    }
}

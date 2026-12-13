package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_STest {

    @Test
    public void testLastEntry() {
        // Create an underlying concurrent navigable map and wrap it with the null‑safe wrapper
        ConcurrentSkipListMap<Integer, String> underlying = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic arguments for the constructor to avoid diamond inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(underlying);

        // 1. When the map is empty, lastEntry() must return null (no NPE)
        assertNull("lastEntry() should return null for an empty map", safe.lastEntry());

        // 2. Populate the map with several entries
        safe.put(10, "ten");
        safe.put(5,  "five");
        safe.put(20, "twenty");
        safe.put(15, "fifteen");

        // 3. Verify that lastEntry() returns the entry with the highest key
        Map.Entry<Integer, String> last = safe.lastEntry();
        assertNotNull("lastEntry() should not be null after entries are added", last);
        assertEquals("The key of the last entry should be the highest key (20)",
                Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the inserted value",
                "twenty", last.getValue());

        // 4. Changing the value via the returned entry must affect the underlying map
        last.setValue("XX");
        assertEquals("The updated value should be reflected in the map",
                "XX", safe.lastEntry().getValue());

        // 5. Removing the last entry via the map and checking again
        safe.remove(20);
        Map.Entry<Integer, String> newLast = safe.lastEntry();
        assertNotNull("After removing the previous last entry, a new last entry should exist", newLast);
        assertEquals("The new last entry should now have key 15",
                Integer.valueOf(15), newLast.getKey());
        assertEquals("The new last entry should retain its original value",
                "fifteen", newLast.getValue());
    }
}

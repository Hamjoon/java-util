package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_STest {

    @Test
    public void testLastEntry() {
        // ----- Scenario 1: empty map should return null -----
        ConcurrentNavigableMap<Integer, String> emptyBase = new ConcurrentSkipListMap<>();
        // ConcurrentNavigableMapNullSafe is not a generic class, so we reference it via the interface type
        ConcurrentNavigableMap<Integer, String> emptySafe = new ConcurrentNavigableMapNullSafe(emptyBase);
        assertNull("lastEntry() on an empty map must return null", emptySafe.lastEntry());

        // ----- Scenario 2: map with several entries -----
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        // Insert entries in non‑sorted order to ensure ordering is handled by the map, not insertion order
        base.put(10, "ten");
        base.put(5,  "five");
        base.put(20, "twenty");
        base.put(15, "fifteen");

        ConcurrentNavigableMap<Integer, String> safe = new ConcurrentNavigableMapNullSafe(base);

        Map.Entry<Integer, String> last = safe.lastEntry();

        // Verify that an entry is returned
        assertNotNull("lastEntry() should not return null when map is non‑empty", last);
        // The highest key in the map is 20
        assertEquals("The key of the last entry should be the highest key", Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the stored value", "twenty", last.getValue());

        // Verify that modifications through the returned entry affect the underlying map (standard Map.Entry contract)
        last.setValue("TWENTY");
        assertEquals("Modifying the entry's value should reflect in the underlying map",
                     "TWENTY", base.get(20));
    }
}

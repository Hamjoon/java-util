package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_descendingMap_26_SBTest {

    @Test
    public void testDescendingMap() {
        // -----------------------------------------------------------------
        // 1. Build a safe map that wraps a natural‑ordering ConcurrentSkipListMap
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> internal = new ConcurrentSkipListMap<>();
        // Explicitly cast null to String so the compiler can infer the generic type
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<>(internal, (String) null);

        // Populate the map
        safe.put(1, "a");
        safe.put(2, "b");
        safe.put(3, "c");

        // -----------------------------------------------------------------
        // 2. Obtain the descending view
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> descending = safe.descendingMap();

        // The implementation should return another ConcurrentNavigableMapNullSafe
        assertTrue("descendingMap() must return a ConcurrentNavigableMapNullSafe instance",
                descending instanceof ConcurrentNavigableMapNullSafe);

        // -----------------------------------------------------------------
        // 3. Verify ordering (firstKey/lastKey) is reversed
        // -----------------------------------------------------------------
        assertEquals("First key of descending map should be the highest original key",
                Integer.valueOf(3), descending.firstKey());
        assertEquals("Last key of descending map should be the lowest original key",
                Integer.valueOf(1), descending.lastKey());

        // -----------------------------------------------------------------
        // 4. Verify iteration order matches descending order
        // -----------------------------------------------------------------
        Map<Integer, String> expectedOrder = new LinkedHashMap<>();
        expectedOrder.put(3, "c");
        expectedOrder.put(2, "b");
        expectedOrder.put(1, "a");

        Iterator<Map.Entry<Integer, String>> it = descending.entrySet().iterator();
        for (Map.Entry<Integer, String> expected : expectedOrder.entrySet()) {
            assertTrue("Descending map should have the same number of entries", it.hasNext());
            Map.Entry<Integer, String> actual = it.next();
            assertEquals(expected.getKey(), actual.getKey());
            assertEquals(expected.getValue(), actual.getValue());
        }
        assertFalse("No more entries should remain in descending map", it.hasNext());

        // -----------------------------------------------------------------
        // 5. Verify that the descending view is live (modifications reflect both ways)
        // -----------------------------------------------------------------
        // Add a new entry via the descending view
        descending.put(4, "d");
        // The original safe map must now contain the new entry
        assertEquals("d", safe.get(4));
        // In descending order the new entry becomes the first entry
        assertEquals(Integer.valueOf(4), descending.firstKey());

        // Remove an entry via the original map and ensure it disappears from the view
        safe.remove(2);
        assertFalse("Key 2 should be removed from the descending view as well", descending.containsKey(2));

        // Add an entry via the original map and ensure it appears in the descending view
        safe.put(0, "z");
        assertTrue("Key 0 should appear in the descending view", descending.containsKey(0));
        assertEquals(Integer.valueOf(0), descending.lastKey());
    }
}

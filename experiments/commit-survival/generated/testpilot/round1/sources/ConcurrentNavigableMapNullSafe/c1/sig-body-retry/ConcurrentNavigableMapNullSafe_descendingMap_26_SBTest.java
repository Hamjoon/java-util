package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests the {@code descendingMap()} implementation of {@link ConcurrentNavigableMapNullSafe}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_SBTest {

    @Test
    public void testDescendingMap() {
        // --------------------------------------------------------------------
        // 1. Build a base map with a known ordering.
        // --------------------------------------------------------------------
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        // Wrap the base map with the null‑safe wrapper.
        // The second argument is a null‑value placeholder; we cast null to String
        // so the generic type V can be inferred correctly.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<>(base, (String) null);

        // --------------------------------------------------------------------
        // 2. Obtain the descending view and verify its type.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> descending = safe.descendingMap();
        assertTrue("descendingMap() should return a ConcurrentNavigableMapNullSafe instance",
                descending instanceof ConcurrentNavigableMapNullSafe);

        // --------------------------------------------------------------------
        // 3. Verify that the iteration order is the reverse of the original.
        // --------------------------------------------------------------------
        List<Integer> keysInDescOrder = new ArrayList<>();
        for (Map.Entry<Integer, String> e : descending.entrySet()) {
            keysInDescOrder.add(e.getKey());
        }
        assertEquals("Descending map should contain keys in reverse order",
                List.of(3, 2, 1), keysInDescOrder);

        // --------------------------------------------------------------------
        // 4. Mutate the descending map and ensure the change is reflected in the
        //    original safe map and the underlying base map.
        // --------------------------------------------------------------------
        descending.put(0, "zero");
        assertEquals("Value inserted via descending map must be visible in the original safe map",
                "zero", safe.get(0));
        assertEquals("Value inserted via descending map must be visible in the underlying base map",
                "zero", base.get(0));

        // --------------------------------------------------------------------
        // 5. Verify that the new entry appears at the correct position in the
        //    descending view (i.e., as the first element).
        // --------------------------------------------------------------------
        List<Integer> refreshedKeys = new ArrayList<>();
        for (Map.Entry<Integer, String> e : descending.entrySet()) {
            refreshedKeys.add(e.getKey());
        }
        assertEquals("After insertion, descending map should start with the new smallest key",
                List.of(0, 3, 2, 1), refreshedKeys);
    }
}

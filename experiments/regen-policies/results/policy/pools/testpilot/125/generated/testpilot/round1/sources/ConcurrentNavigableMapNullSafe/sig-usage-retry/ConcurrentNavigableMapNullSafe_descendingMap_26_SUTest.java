package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_descendingMap_26_SUTest {

    @Test
    public void testDescendingMap() {
        // -----------------------------------------------------------------
        // 1. Build a normal ConcurrentNavigableMap and wrap it with the
        //    null‑safe decorator.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        // Explicitly specify the generic arguments for the constructor to avoid
        // type‑inference issues on older Java versions.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // -----------------------------------------------------------------
        // 2. Obtain the descending view and verify its basic contract.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> desc = safeMap.descendingMap();
        assertNotNull("descendingMap() must not return null", desc);

        // firstKey of the descending map should be the original lastKey
        assertEquals("firstKey of descending map should be 3", Integer.valueOf(3), desc.firstKey());
        // lastKey of the descending map should be the original firstKey
        assertEquals("lastKey of descending map should be 1", Integer.valueOf(1), desc.lastKey());

        // -----------------------------------------------------------------
        // 3. Verify the iteration order of the descending map.
        // -----------------------------------------------------------------
        NavigableSet<Integer> descKeySet = desc.descendingKeySet(); // still descending order
        List<Integer> observed = new ArrayList<>();
        for (Integer k : descKeySet) {
            observed.add(k);
        }
        List<Integer> expected = List.of(3, 2, 1);
        assertEquals("Keys must appear in reverse order", expected, observed);

        // -----------------------------------------------------------------
        // 4. Mutate the descending map and ensure the changes are reflected
        //    in the original (safe) map.
        // -----------------------------------------------------------------
        desc.put(0, "zero");
        assertEquals("Original map must contain the newly added entry", "zero", safeMap.get(0));
        // After adding 0, the descending map's lastKey should become 0
        assertEquals("lastKey of descending map should now be 0", Integer.valueOf(0), desc.lastKey());

        // -----------------------------------------------------------------
        // 5. Null‑safety: calling get(null) on the descending view must not
        //    throw NPE and must simply return null.
        // -----------------------------------------------------------------
        assertNull("get(null) on descending map should return null, not throw", desc.get(null));

        // -----------------------------------------------------------------
        // 6. Verify that removing via the descending view also updates the
        //    original map.
        // -----------------------------------------------------------------
        String removed = desc.remove(2);
        assertEquals("Removed value must be 'two'", "two", removed);
        assertFalse("Original map must no longer contain key 2", safeMap.containsKey(2));
        assertFalse("Descending map must no longer contain key 2", desc.containsKey(2));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_SBUTest {

    @Test
    public void testDescendingMap() {
        // -----------------------------------------------------------------
        // 1. Build a simple forward‑ordered map and wrap it with the null‑safe
        //    implementation.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> forward = new ConcurrentSkipListMap<>();
        forward.put(1, "one");
        forward.put(2, "two");
        forward.put(3, "three");

        // Explicit type arguments are required so the compiler can infer the
        // type of the second (null) argument.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(forward, (String) null);

        // -----------------------------------------------------------------
        // 2. Obtain the descending view.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> descending = safeMap.descendingMap();

        // The descending map must also be a null‑safe wrapper.
        assertTrue("descending map should be a ConcurrentNavigableMapNullSafe",
                descending instanceof ConcurrentNavigableMapNullSafe);

        // -----------------------------------------------------------------
        // 3. Verify ordering is reversed.
        // -----------------------------------------------------------------
        assertEquals("First key of descending map should be the original last key",
                Integer.valueOf(3), descending.firstKey());
        assertEquals("Last key of descending map should be the original first key",
                Integer.valueOf(1), descending.lastKey());

        // The key set should be in reverse order.
        NavigableSet<Integer> descKeySet = descending.descendingKeySet(); // double‑reverse → original order
        assertArrayEquals("Key set of double‑reversed view should match original order",
                new Integer[]{1, 2, 3},
                descKeySet.toArray(new Integer[0]));

        // -----------------------------------------------------------------
        // 4. Verify normal map operations work through the descending view.
        // -----------------------------------------------------------------
        assertEquals("Value for key 2 must be accessible via descending map",
                "two", descending.get(2));

        // Adding a new entry through the descending view must affect the original map.
        descending.put(0, "zero");
        assertEquals("Entry added via descending map must be visible in the original safe map",
                "zero", safeMap.get(0));
        assertEquals("Original forward map must also contain the new entry",
                "zero", forward.get(0));

        // Removing an entry via the descending view must remove it from the original map.
        String removed = descending.remove(3);
        assertEquals("Removed value must be the original one", "three", removed);
        assertNull("Key 3 must no longer be present in the original safe map", safeMap.get(3));
        assertNull("Key 3 must no longer be present in the underlying map", forward.get(3));

        // -----------------------------------------------------------------
        // 5. Null‑safety: get(null) should return null rather than throwing NPE.
        // -----------------------------------------------------------------
        assertNull("Calling get(null) on a null‑safe descending map must return null",
                descending.get(null));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_SBUTest {

    @Test
    public void testDescendingMap() {
        // Arrange: create a natural‑ordered ConcurrentSkipListMap and wrap it.
        ConcurrentSkipListMap<Integer, String> internal = new ConcurrentSkipListMap<>();
        internal.put(1, "one");
        internal.put(2, "two");
        internal.put(3, "three");

        // The second argument (default value for null keys) must be cast so the compiler can infer the type.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<>(internal, (String) null);

        // Act: obtain the descending view.
        ConcurrentNavigableMap<Integer, String> descending = safeMap.descendingMap();

        // Assert: the view is non‑null and of the expected type.
        assertNotNull(descending);
        assertThat(descending, instanceOf(ConcurrentNavigableMap.class));

        // The first key of the descending map should be the original map's last key.
        assertEquals(Integer.valueOf(3), descending.firstKey());
        // The last key of the descending map should be the original map's first key.
        assertEquals(Integer.valueOf(1), descending.lastKey());

        // The key set should iterate in reverse order.
        NavigableSet<Integer> descKeySet = descending.keySet();
        List<Integer> observed = new ArrayList<>(descKeySet);
        assertThat(observed, contains(3, 2, 1));

        // Mutating the descending map must affect the original map.
        descending.put(0, "zero");
        assertEquals("zero", internal.get(0));
        // After insertion, the descending map's last key should be the newly added smallest key.
        assertEquals(Integer.valueOf(0), descending.lastKey());

        // Verify that the original map now contains the new entry and its ordering is unchanged.
        assertEquals(Integer.valueOf(0), safeMap.firstKey());
        assertEquals(Integer.valueOf(3), safeMap.lastKey());
    }
}

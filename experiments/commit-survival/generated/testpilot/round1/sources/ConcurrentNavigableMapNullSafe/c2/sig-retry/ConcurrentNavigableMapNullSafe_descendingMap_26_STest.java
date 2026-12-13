package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#descendingMap()}.
 */
public class ConcurrentNavigableMapNullSafe_descendingMap_26_STest {

    @Test
    public void testDescendingMap() {
        // ----- Scenario 1: underlying map is non‑null -----
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        // Explicit generic type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);
        ConcurrentNavigableMap<Integer, String> desc = safe.descendingMap();

        // Verify that the keys are iterated in reverse order.
        Iterator<Integer> it = desc.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // Verify that look‑ups work as expected.
        assertEquals("two", desc.get(2));

        // Modifications through the descending view must affect the underlying map.
        desc.remove(2);
        assertFalse(base.containsKey(2));
        assertNull(desc.get(2));

        // ----- Scenario 2: underlying map is null (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<Integer, String> safeNull =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        ConcurrentNavigableMap<Integer, String> descNull = safeNull.descendingMap();

        // The descending map should be empty and never throw NPEs.
        assertTrue(descNull.isEmpty());
        assertNull(descNull.get(1));
    }
}

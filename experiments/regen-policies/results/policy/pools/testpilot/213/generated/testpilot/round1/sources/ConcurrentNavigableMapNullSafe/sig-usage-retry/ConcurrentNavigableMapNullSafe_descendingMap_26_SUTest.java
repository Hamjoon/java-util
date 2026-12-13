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
public class ConcurrentNavigableMapNullSafe_descendingMap_26_SUTest {

    @Test
    public void testDescendingMap() {
        // Set up a natural‑order map with a few entries.
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");

        // Wrap it with the null‑safe implementation.
        // Explicitly specify the generic type arguments to avoid inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap = new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // Obtain the descending view.
        ConcurrentNavigableMap<Integer, String> desc = safeMap.descendingMap();

        // 1. Verify that the keys are iterated in reverse order.
        Iterator<Integer> it = desc.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // 2. Verify that normal map operations work on the view.
        assertEquals("two", desc.get(2));

        // 3. Changes made through the descending map must be reflected in the original map.
        desc.put(4, "four");
        assertEquals("four", safeMap.get(4));

        // The newly added key should now appear first in the descending order.
        Iterator<Integer> it2 = safeMap.descendingMap().keySet().iterator();
        assertEquals(Integer.valueOf(4), it2.next());

        // 4. A second call to descendingMap() should restore the natural order.
        ConcurrentNavigableMap<Integer, String> ascAgain = desc.descendingMap();
        Iterator<Integer> ascIt = ascAgain.keySet().iterator();
        assertEquals(Integer.valueOf(1), ascIt.next());
        assertEquals(Integer.valueOf(2), ascIt.next());
        assertEquals(Integer.valueOf(3), ascIt.next());
        assertEquals(Integer.valueOf(4), ascIt.next());
        assertFalse(ascIt.hasNext());
    }
}

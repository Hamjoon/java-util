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
public class ConcurrentNavigableMapNullSafe_descendingMap_26_SBTest {

    @Test
    public void testDescendingMap() {
        // Set up a natural‑ordered ConcurrentNavigableMap with a few entries.
        ConcurrentNavigableMap<Integer, String> original = new ConcurrentSkipListMap<>();
        original.put(1, "one");
        original.put(2, "two");
        original.put(3, "three");

        // Wrap it with the null‑safe wrapper.
        // The explicit generic arguments and cast of the null value are required
        // so the compiler can infer the correct types.
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(original, (String) null);

        // Obtain the descending map.
        ConcurrentNavigableMap<Integer, String> descending = safe.descendingMap();

        // The returned map should be a new wrapper, not the same instance.
        assertNotSame("descendingMap should return a new wrapper instance", safe, descending);
        assertTrue("descendingMap should be an instance of ConcurrentNavigableMapNullSafe",
                descending instanceof ConcurrentNavigableMapNullSafe);

        // Verify ordering: firstKey should be the original lastKey, and iteration order reversed.
        assertEquals(Integer.valueOf(3), descending.firstKey());
        assertEquals(Integer.valueOf(1), descending.lastKey());

        Iterator<Integer> it = descending.keySet().iterator();
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse("No more elements expected in descending map iterator", it.hasNext());

        // Mutations on the descending map must be reflected in the underlying original map.
        descending.put(0, "zero");
        assertEquals("zero", original.get(0));
        // The safe wrapper should also see the new entry.
        assertEquals("zero", safe.get(0));
    }
}

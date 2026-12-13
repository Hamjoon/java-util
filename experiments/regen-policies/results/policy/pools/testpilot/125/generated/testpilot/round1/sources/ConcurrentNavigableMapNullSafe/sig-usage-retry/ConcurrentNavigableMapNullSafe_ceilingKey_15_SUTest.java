package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SUTest {

    @Test
    public void testCeilingKey() {
        // -----------------------------------------------------------------
        // Arrange – create a simple underlying map and wrap it with the
        // null‑safe decorator.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(3, "three");
        base.put(5, "five");

        // The ConcurrentNavigableMapNullSafe class is not generic, therefore we
        // instantiate it as a raw type and assign it to a typed reference.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<Integer, String> map =
                (ConcurrentNavigableMap<Integer, String>) new ConcurrentNavigableMapNullSafe(base);

        // -----------------------------------------------------------------
        // Act & Assert – normal ceilingKey behaviour
        // -----------------------------------------------------------------
        // key smaller than the smallest entry → returns the smallest key
        assertEquals(Integer.valueOf(1), map.ceilingKey(0));

        // key exactly equal to an existing key → returns that key
        assertEquals(Integer.valueOf(3), map.ceilingKey(3));

        // key between two existing keys → returns the next higher key
        assertEquals(Integer.valueOf(5), map.ceilingKey(4));

        // key greater than any entry → returns null
        assertNull(map.ceilingKey(6));

        // -----------------------------------------------------------------
        // Act & Assert – null‑safety
        // -----------------------------------------------------------------
        // The implementation is defined to be null‑safe; a null argument
        // must not throw NPE and should simply return null.
        assertNull(map.ceilingKey(null));

        // -----------------------------------------------------------------
        // Verify that the underlying map has not been altered by the calls.
        // -----------------------------------------------------------------
        assertEquals(3, base.size());
        assertTrue(base.containsKey(1));
        assertTrue(base.containsKey(3));
        assertTrue(base.containsKey(5));
    }
}

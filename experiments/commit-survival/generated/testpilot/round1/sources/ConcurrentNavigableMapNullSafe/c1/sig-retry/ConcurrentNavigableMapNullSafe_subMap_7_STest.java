package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, Object)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_7_STest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // Setup a real ConcurrentNavigableMap and wrap it with the null‑safe
        // implementation.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> base = new ConcurrentSkipListMap<>();
        base.put("a", 1);
        base.put("b", 2);
        base.put("c", 3);

        // The ConcurrentNavigableMapNullSafe class is not generic, so we create it
        // using a raw type and assign the result to a generic reference.
        @SuppressWarnings("unchecked")
        ConcurrentNavigableMap<String, Integer> safe =
                (ConcurrentNavigableMap<String, Integer>) new ConcurrentNavigableMapNullSafe(base);

        // --------------------------------------------------------------------
        // Obtain a sub‑map view and verify that it contains the expected entries.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub = safe.subMap("a", "c");

        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertTrue("Sub‑map must contain key \"a\"", sub.containsKey("a"));
        assertTrue("Sub‑map must contain key \"b\"", sub.containsKey("b"));
        assertFalse("Sub‑map must not contain key \"c\" (upper bound is exclusive)", sub.containsKey("c"));
        assertEquals(Integer.valueOf(1), sub.get("a"));
        assertEquals(Integer.valueOf(2), sub.get("b"));

        // --------------------------------------------------------------------
        // Changes made through the sub‑map must be reflected in the underlying map.
        // --------------------------------------------------------------------
        sub.remove("a");
        assertFalse("Removal via sub‑map must affect the underlying map", base.containsKey("a"));
        assertEquals("Underlying map should now have size 2", 2, base.size());

        // --------------------------------------------------------------------
        // Verify that an illegal range (fromKey > toKey) results in the same
        // exception that a regular NavigableMap would throw.
        // --------------------------------------------------------------------
        try {
            safe.subMap("c", "a");
            fail("Expected IllegalArgumentException when fromKey > toKey");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do.
        }
    }
}

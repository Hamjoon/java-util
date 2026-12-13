package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_subMap_7_STest {

    @Test
    public void testSubMap() {
        // -----------------------------------------------------------------
        // 1. Build a normal ConcurrentNavigableMap and wrap it with the
        //    null‑safe decorator.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");
        base.put(5, "five");

        // Explicit type arguments are required for the wrapper class.
        ConcurrentNavigableMap<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // -----------------------------------------------------------------
        // 2. Normal subMap behaviour (fromKey inclusive, toKey exclusive)
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> sub = safe.subMap(2, 4);
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertEquals("two", sub.get(2));
        assertEquals("three", sub.get(3));
        assertNull("Key 4 is exclusive, should not be present", sub.get(4));

        // -----------------------------------------------------------------
        // 3. Verify that the returned sub‑map is a *view* of the original map.
        //    Removing an entry from the backing map must be reflected.
        // -----------------------------------------------------------------
        base.remove(2);
        assertFalse("Removed key must disappear from sub‑map view", sub.containsKey(2));
        assertEquals("Sub‑map size must shrink after removal from backing map", 1, sub.size());

        // -----------------------------------------------------------------
        // 4. Illegal argument: fromKey > toKey must throw IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            safe.subMap(4, 2);
            fail("Expected IllegalArgumentException when fromKey > toKey");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }

        // -----------------------------------------------------------------
        // 5. Null handling – the null‑safe wrapper should return an empty map
        //    rather than throwing NPE (the contract of this class).
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<Integer, String> nullFrom = safe.subMap(null, 3);
        assertTrue("subMap(null, toKey) should be empty", nullFrom.isEmpty());

        ConcurrentNavigableMap<Integer, String> nullTo = safe.subMap(2, null);
        assertTrue("subMap(fromKey, null) should be empty", nullTo.isEmpty());

        ConcurrentNavigableMap<Integer, String> bothNull = safe.subMap(null, null);
        assertTrue("subMap(null, null) should be empty", bothNull.isEmpty());
    }
}

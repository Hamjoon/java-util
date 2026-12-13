package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, Object)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_7_SUTest {

    @Test
    public void testSubMap() {
        // -----------------------------------------------------------------
        // 1. Build a backing ConcurrentSkipListMap and wrap it with the
        //    Null‑safe decorator.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("A", 1);
        backing.put("B", 2);
        backing.put("C", 3);
        backing.put("D", 4);
        // Explicitly specify the generic arguments for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap = new ConcurrentNavigableMapNullSafe<String, Integer>(backing);

        // -----------------------------------------------------------------
        // 2. Obtain a sub‑map view using the method under test.
        //    According to NavigableMap contract, subMap(fromKey, toKey)
        //    is fromKey inclusive and toKey exclusive.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub = safeMap.subMap("B", "D");

        // -----------------------------------------------------------------
        // 3. Verify that the view contains exactly the expected entries.
        // -----------------------------------------------------------------
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertTrue("Sub‑map must contain key B", sub.containsKey("B"));
        assertTrue("Sub‑map must contain key C", sub.containsKey("C"));
        assertFalse("Sub‑map must not contain key D (exclusive upper bound)", sub.containsKey("D"));
        assertEquals(Integer.valueOf(2), sub.get("B"));
        assertEquals(Integer.valueOf(3), sub.get("C"));

        // -----------------------------------------------------------------
        // 4. Mutations on the sub‑map must be reflected in the original map.
        // -----------------------------------------------------------------
        sub.remove("B");
        assertFalse("Key B should be removed from sub‑map", sub.containsKey("B"));
        assertFalse("Key B should be removed from the backing map", safeMap.containsKey("B"));
        assertEquals("Backing map size should shrink accordingly", 3, safeMap.size());

        // -----------------------------------------------------------------
        // 5. Adding a new entry via the sub‑map must appear in the backing map.
        // -----------------------------------------------------------------
        sub.put("B", 22);
        assertTrue("Key B should be present again in sub‑map", sub.containsKey("B"));
        assertEquals(Integer.valueOf(22), safeMap.get("B"));
        assertEquals("Backing map size should be restored", 4, safeMap.size());

        // -----------------------------------------------------------------
        // 6. Verify that the sub‑map view respects the original ordering.
        // -----------------------------------------------------------------
        String firstKey = sub.firstKey();
        String lastKey = sub.lastKey();
        assertEquals("First key in sub‑map should be B", "B", firstKey);
        assertEquals("Last key in sub‑map should be C", "C", lastKey);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_STest {

    @Test
    public void testCeilingKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        // The wrapper allows a null key – we store a value for it as well.
        map.put(null, 0);

        // 1. Exact match – should return the same key.
        assertEquals("a", map.ceilingKey("a"));

        // 2. Key between existing keys – should return the next higher key.
        assertEquals("c", map.ceilingKey("b"));

        // 3. Key greater than any existing key – should return null.
        assertNull(map.ceilingKey("z"));

        // 4. Null key – the null‑safe implementation should treat null as the
        //    lowest possible key and therefore return null (the ceiling of null
        //    is null itself because null is stored explicitly).
        assertNull(map.ceilingKey(null));

        // 5. When the map does not contain a null entry, ceilingKey(null) should
        //    still return null rather than throwing NPE.
        ConcurrentNavigableMapNullSafe<String, Integer> mapWithoutNull = new ConcurrentNavigableMapNullSafe<>();
        mapWithoutNull.put("a", 1);
        mapWithoutNull.put("b", 2);
        assertNull(mapWithoutNull.ceilingKey(null));
    }
}

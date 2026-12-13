package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_STest {

    @Test
    public void testSubMap() {
        // -----------------------------------------------------------------
        // Set up a base ConcurrentNavigableMap and wrap it with the null‑safe
        // implementation.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> base = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic arguments for the constructor to avoid
        // type‑inference issues.
        ConcurrentNavigableMapNullSafe<String, Integer> safe = new ConcurrentNavigableMapNullSafe<String, Integer>(base);

        // Populate the map with a predictable ordering.
        safe.put("a", 1);
        safe.put("b", 2);
        safe.put("c", 3);
        safe.put("d", 4);

        // ---------------------------------------------------------------
        // 1. Inclusive lower bound, exclusive upper bound.
        //    subMap("b", true, "c", false) should contain only "b".
        // ---------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub1 = safe.subMap("b", true, "c", false);
        assertEquals("Sub‑map size should be 1", 1, sub1.size());
        assertTrue("Sub‑map should contain key \"b\"", sub1.containsKey("b"));
        assertFalse("Sub‑map should not contain key \"c\"", sub1.containsKey("c"));
        assertEquals("Value for key \"b\" should be 2", Integer.valueOf(2), sub1.get("b"));

        // ---------------------------------------------------------------
        // 2. Null lower bound (treated as the start of the map), inclusive upper bound.
        //    subMap(null, true, "c", true) should contain "a", "b", "c".
        // ---------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub2 = safe.subMap(null, true, "c", true);
        assertEquals("Sub‑map size should be 3", 3, sub2.size());
        assertTrue("Sub‑map should contain key \"a\"", sub2.containsKey("a"));
        assertTrue("Sub‑map should contain key \"b\"", sub2.containsKey("b"));
        assertTrue("Sub‑map should contain key \"c\"", sub2.containsKey("c"));
        assertFalse("Sub‑map should not contain key \"d\"", sub2.containsKey("d"));
        assertEquals(Integer.valueOf(1), sub2.get("a"));
        assertEquals(Integer.valueOf(2), sub2.get("b"));
        assertEquals(Integer.valueOf(3), sub2.get("c"));

        // ---------------------------------------------------------------
        // 3. Exclusive lower bound, null upper bound (treated as the end of the map).
        //    subMap("b", false, null, true) should contain "c" and "d".
        // ---------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> sub3 = safe.subMap("b", false, null, true);
        assertEquals("Sub‑map size should be 2", 2, sub3.size());
        assertFalse("Sub‑map should not contain key \"b\"", sub3.containsKey("b"));
        assertTrue("Sub‑map should contain key \"c\"", sub3.containsKey("c"));
        assertTrue("Sub‑map should contain key \"d\"", sub3.containsKey("d"));
        assertEquals(Integer.valueOf(3), sub3.get("c"));
        assertEquals(Integer.valueOf(4), sub3.get("d"));

        // ---------------------------------------------------------------
        // 4. Verify that changes to the sub‑map are reflected in the original map.
        // ---------------------------------------------------------------
        sub3.remove("c");
        assertFalse("Original map should no longer contain key \"c\" after removal via sub‑map", safe.containsKey("c"));
        assertEquals("Original map size should now be 3", 3, safe.size());

        // Re‑add the removed entry through the sub‑map to ensure the view is live.
        sub3.put("c", 33);
        assertEquals("Re‑added value should be visible in the original map", Integer.valueOf(33), safe.get("c"));
    }
}

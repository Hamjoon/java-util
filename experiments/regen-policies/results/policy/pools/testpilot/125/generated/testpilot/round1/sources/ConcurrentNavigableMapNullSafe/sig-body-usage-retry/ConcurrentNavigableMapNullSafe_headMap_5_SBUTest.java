package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_SBUTest {

    @Test
    public void testHeadMap() {
        // --------------------------------------------------------------------
        // Setup: a natural‑ordered ConcurrentSkipListMap wrapped by the null‑safe
        // implementation.  The wrapper should allow a null key (which the
        // underlying map does not) and should correctly mask it for ordering.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        // Explicit cast of null is required so the compiler can infer the generic type.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(internal, (String) null);

        // Populate with a null key and several regular keys.
        map.put(null, 0);
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // --------------------------------------------------------------------
        // 1. headMap(toKey = null, inclusive = true)
        //    Expected: only the null entry is present.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headNullInc = map.headMap(null, true);
        assertEquals("headMap(null, true) should contain exactly the null key", 1, headNullInc.size());
        assertTrue("headMap(null, true) must contain the null key", headNullInc.containsKey(null));
        assertEquals(Integer.valueOf(0), headNullInc.get(null));

        // --------------------------------------------------------------------
        // 2. headMap(toKey = null, inclusive = false)
        //    Expected: empty map because nothing is less than the null sentinel.
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headNullExc = map.headMap(null, false);
        assertTrue("headMap(null, false) should be empty", headNullExc.isEmpty());

        // --------------------------------------------------------------------
        // 3. headMap(toKey = "C", inclusive = true)
        //    Expected: null, "A", "B", "C"
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headCInc = map.headMap("C", true);
        assertEquals("headMap(\"C\", true) size", 4, headCInc.size());
        assertTrue(headCInc.containsKey(null));
        assertTrue(headCInc.containsKey("A"));
        assertTrue(headCInc.containsKey("B"));
        assertTrue(headCInc.containsKey("C"));
        assertFalse(headCInc.containsKey("D"));
        assertEquals(Integer.valueOf(3), headCInc.get("C"));

        // --------------------------------------------------------------------
        // 4. headMap(toKey = "C", inclusive = false)
        //    Expected: null, "A", "B"
        // --------------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> headCExc = map.headMap("C", false);
        assertEquals("headMap(\"C\", false) size", 3, headCExc.size());
        assertTrue(headCExc.containsKey(null));
        assertTrue(headCExc.containsKey("A"));
        assertTrue(headCExc.containsKey("B"));
        assertFalse(headCExc.containsKey("C"));
        assertFalse(headCExc.containsKey("D"));

        // --------------------------------------------------------------------
        // 5. Mutability: changes in the sub‑view must affect the backing map.
        // --------------------------------------------------------------------
        headCExc.remove("A");
        assertFalse("Removal via headMap view must remove from original map", map.containsKey("A"));
        assertFalse("Removed key must disappear from the view as well", headCExc.containsKey("A"));

        // Adding a new entry through the view should also be reflected.
        // "E" is greater than "C" – the view must reject it with IllegalArgumentException.
        try {
            headCExc.put("E", 5);
            fail("Putting a key outside the headMap range should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Verify that the illegal put did not affect the underlying map.
        assertFalse("Key \"E\" must not be present because it lies outside the headMap range",
                map.containsKey("E"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_6_SBUTest {

    @Test
    public void testTailMap() {
        // --------------------------------------------------------------------
        // 1. Build a simple underlying map and wrap it with the null‑safe view.
        // --------------------------------------------------------------------
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        internal.put("A", 1);
        internal.put("B", 2);
        internal.put("C", 3);

        // Explicit generic type arguments are required because the second
        // constructor argument is null and the compiler cannot infer V.
        ConcurrentNavigableMapNullSafe<String, Integer> safe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal, (Integer) null);

        // --------------------------------------------------------------
        // 2. Inclusive tailMap – should contain the fromKey and all higher.
        // --------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> inclusive = safe.tailMap("B", true);
        assertEquals("Inclusive tailMap should have 2 entries", 2, inclusive.size());
        assertTrue("Inclusive tailMap must contain key B", inclusive.containsKey("B"));
        assertTrue("Inclusive tailMap must contain key C", inclusive.containsKey("C"));
        assertFalse("Inclusive tailMap must not contain key A", inclusive.containsKey("A"));

        // --------------------------------------------------------------
        // 3. Exclusive tailMap – should NOT contain the fromKey.
        // --------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> exclusive = safe.tailMap("B", false);
        assertEquals("Exclusive tailMap should have 1 entry", 1, exclusive.size());
        assertFalse("Exclusive tailMap must not contain key B", exclusive.containsKey("B"));
        assertTrue("Exclusive tailMap must contain key C", exclusive.containsKey("C"));
        assertFalse("Exclusive tailMap must not contain key A", exclusive.containsKey("A"));

        // --------------------------------------------------------------
        // 4. Null‑key handling – the wrapper masks null keys, so a tailMap
        //    starting at null (inclusive) must return the whole map.
        // --------------------------------------------------------------
        safe.put(null, 0); // adds a null key via the null‑safe wrapper
        ConcurrentNavigableMap<String, Integer> nullInclusive = safe.tailMap(null, true);
        Set<Map.Entry<String, Integer>> entrySet = nullInclusive.entrySet();

        // The map now contains four entries: null, A, B, C
        assertEquals("TailMap from null (inclusive) should contain all 4 entries",
                4, entrySet.size());

        // Verify that the null key is present and maps to 0
        assertTrue("Result must contain the null key", nullInclusive.containsKey(null));
        assertEquals("Null key must map to 0", Integer.valueOf(0), nullInclusive.get(null));

        // --------------------------------------------------------------
        // 5. Mutability – changes in the sub‑map view must reflect in the
        //    original map and vice‑versa.
        // --------------------------------------------------------------
        inclusive.put("D", 4); // add via inclusive view
        assertTrue("Original map must now contain D", safe.containsKey("D"));
        assertEquals("Value for D must be 4", Integer.valueOf(4), safe.get("D"));

        // Remove via exclusive view and verify removal from original
        exclusive.remove("C");
        assertFalse("Original map must no longer contain C after removal via exclusive view",
                safe.containsKey("C"));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#headMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_headMap_5_SBTest {

    @Test
    public void testHeadMap() {
        // Create a simple underlying ConcurrentNavigableMap (natural ordering)
        ConcurrentNavigableMap<String, Integer> underlying = new ConcurrentSkipListMap<>();

        // Wrap it with the null‑safe implementation (no custom comparator needed for natural order)
        // Explicit generic type arguments are required to avoid type‑inference issues.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(underlying, null);

        // Populate the map
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // ----- exclusive headMap -----
        ConcurrentNavigableMap<String, Integer> exclusiveHead = map.headMap("b", false);
        // The returned map should be a null‑safe wrapper
        assertTrue("headMap should return a ConcurrentNavigableMapNullSafe instance",
                exclusiveHead instanceof ConcurrentNavigableMapNullSafe);
        // It must contain only the keys strictly less than "b"
        assertEquals("Exclusive headMap size", 1, exclusiveHead.size());
        assertTrue("Exclusive headMap must contain key \"a\"", exclusiveHead.containsKey("a"));
        assertFalse("Exclusive headMap must not contain key \"b\"", exclusiveHead.containsKey("b"));
        assertFalse("Exclusive headMap must not contain key \"c\"", exclusiveHead.containsKey("c"));

        // Modifying the exclusive headMap must affect the original map (view semantics)
        exclusiveHead.remove("a");
        assertFalse("Original map must no longer contain \"a\" after removal via headMap", map.containsKey("a"));
        assertEquals("Original map size after removal", 2, map.size());

        // ----- inclusive headMap -----
        // Re‑insert "a" for the next part of the test
        map.put("a", 1);

        ConcurrentNavigableMap<String, Integer> inclusiveHead = map.headMap("b", true);
        assertTrue("headMap should return a ConcurrentNavigableMapNullSafe instance",
                inclusiveHead instanceof ConcurrentNavigableMapNullSafe);
        // It must contain keys less than or equal to "b"
        assertEquals("Inclusive headMap size", 2, inclusiveHead.size());
        assertTrue("Inclusive headMap must contain key \"a\"", inclusiveHead.containsKey("a"));
        assertTrue("Inclusive headMap must contain key \"b\"", inclusiveHead.containsKey("b"));
        assertFalse("Inclusive headMap must not contain key \"c\"", inclusiveHead.containsKey("c"));

        // Verify that changes through the inclusive headMap are reflected in the original map
        inclusiveHead.put("b", 20);
        assertEquals("Value for \"b\" must be updated in original map", Integer.valueOf(20), map.get("b"));
    }
}

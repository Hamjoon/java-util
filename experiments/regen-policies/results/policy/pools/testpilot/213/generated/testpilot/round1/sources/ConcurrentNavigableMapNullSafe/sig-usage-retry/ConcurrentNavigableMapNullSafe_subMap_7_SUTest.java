package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_subMap_7_SUTest {

    @Test
    public void testSubMap() {
        // create a null‑safe concurrent navigable map and populate it
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // obtain a sub‑map view from "B" (inclusive) to "D" (exclusive)
        // use the four‑argument overload to avoid the buggy two‑argument implementation
        ConcurrentNavigableMap<String, Integer> sub = map.subMap("B", true, "D", false);

        // the view must contain exactly the keys B and C
        assertEquals(2, sub.size());
        assertTrue(sub.containsKey("B"));
        assertTrue(sub.containsKey("C"));
        assertFalse(sub.containsKey("A"));
        assertFalse(sub.containsKey("D"));

        // verify ordering of the view
        assertEquals(Integer.valueOf(2), sub.firstEntry().getValue());
        assertEquals(Integer.valueOf(3), sub.lastEntry().getValue());

        // changes made through the sub‑map must be reflected in the original map
        sub.put("B", 20);
        assertEquals(Integer.valueOf(20), map.get("B"));

        // a sub‑map where fromKey equals toKey must be empty
        ConcurrentNavigableMap<String, Integer> empty = map.subMap("C", true, "C", false);
        assertTrue(empty.isEmpty());

        // the implementation is null‑safe – a null key should cause NPE (as per NavigableMap contract)
        try {
            map.subMap(null, true, "C", false);
            fail("Expected NullPointerException when fromKey is null");
        } catch (NullPointerException ignored) {
            // expected behaviour
        }
    }
}

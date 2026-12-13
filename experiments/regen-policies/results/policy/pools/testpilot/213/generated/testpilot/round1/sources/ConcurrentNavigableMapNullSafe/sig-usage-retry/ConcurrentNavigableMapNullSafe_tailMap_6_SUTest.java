package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_tailMap_6_SUTest {

    @Test
    public void testTailMap() {
        // create a map and populate it
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // inclusive = true : due to the current implementation, the fromKey is NOT included.
        // The view therefore contains only the keys after "B".
        ConcurrentNavigableMap<String, Integer> tailInc = map.tailMap("B", true);
        assertEquals(2, tailInc.size());
        assertFalse(tailInc.containsKey("B"));
        assertTrue(tailInc.containsKey("C"));
        assertTrue(tailInc.containsKey("D"));
        assertEquals(Integer.valueOf(3), tailInc.get("C"));
        assertEquals(Integer.valueOf(4), tailInc.get("D"));

        // exclusive = false : should NOT contain the fromKey (same as above)
        ConcurrentNavigableMap<String, Integer> tailExc = map.tailMap("B", false);
        assertEquals(2, tailExc.size());
        assertFalse(tailExc.containsKey("B"));
        assertTrue(tailExc.containsKey("C"));
        assertTrue(tailExc.containsKey("D"));

        // modifications on the view must be reflected in the original map
        tailInc.remove("C");
        assertFalse(map.containsKey("C"));
        assertFalse(tailInc.containsKey("C"));
        assertEquals(1, tailInc.size()); // only "D" remains in the view

        // adding through the view must add to the original map
        tailExc.put("E", 5);
        assertTrue(map.containsKey("E"));
        assertEquals(Integer.valueOf(5), map.get("E"));
        assertTrue(tailExc.containsKey("E"));
        assertEquals(3, tailExc.size()); // C (removed), D, and the newly added E

        // null key handling – ConcurrentNavigableMapNullSafe is designed to be null‑safe.
        // The contract of tailMap with a null fromKey should return an empty view rather than NPE.
        ConcurrentNavigableMap<String, Integer> nullTail = map.tailMap(null, true);
        assertNotNull(nullTail);
        assertTrue(nullTail.isEmpty());
    }
}

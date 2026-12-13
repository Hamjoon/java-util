package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentNavigableMapNullSafe_subMap_7_SBTest {

    @Test
    public void testSubMap() {
        // ----- arrange -------------------------------------------------------
        // underlying map that the null‑safe wrapper will delegate to
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");

        // wrap the map with the class under test
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // ----- act -----------------------------------------------------------
        // normal sub‑map (fromKey inclusive, toKey exclusive)
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, 4);

        // ----- assert --------------------------------------------------------
        // sub‑map should contain exactly the expected entries
        assertEquals("sub‑map size", 2, sub.size());
        assertTrue("sub‑map should contain key 2", sub.containsKey(2));
        assertTrue("sub‑map should contain key 3", sub.containsKey(3));
        assertFalse("sub‑map should not contain key 4 (exclusive)", sub.containsKey(4));

        // modifications through the view must affect the backing map
        sub.put(2, "TWO");
        assertEquals("backing map reflects change made via sub‑map", "TWO", base.get(2));

        // ----- null‑key handling ---------------------------------------------
        // the implementation is expected to be null‑safe: a null fromKey or toKey
        // should not throw NPE but instead yield an empty map view.
        ConcurrentNavigableMap<Integer, String> nullFrom = map.subMap(null, 3);
        assertTrue("sub‑map with null fromKey should be empty", nullFrom.isEmpty());

        ConcurrentNavigableMap<Integer, String> nullTo = map.subMap(2, null);
        assertTrue("sub‑map with null toKey should be empty", nullTo.isEmpty());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_subMap_4_STest {

    @Test
    public void testSubMap() {
        // --------------------------------------------------------------------
        // Arrange – create a null‑safe concurrent navigable map and populate it
        // --------------------------------------------------------------------
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(
                new ConcurrentSkipListMap<Integer, String>());

        map.put(1, "a");
        map.put(2, "b");
        map.put(3, "c");
        map.put(4, "d");
        map.put(5, "e");

        // --------------------------------------------------------------
        // Act – obtain three different sub‑maps exercising the inclusive
        // flags and the null‑key handling (null means “unbounded”)
        // --------------------------------------------------------------
        // 1. fromKey = 2 (inclusive), toKey = 4 (exclusive) → should contain 2,3
        ConcurrentNavigableMap<Integer, String> sub1 = map.subMap(2, true, 4, false);

        // 2. fromKey = null (treated as start), toKey = 3 (inclusive) → 1,2,3
        ConcurrentNavigableMap<Integer, String> sub2 = map.subMap(null, true, 3, true);

        // 3. fromKey = 3 (exclusive), toKey = null (treated as end) → 4,5
        ConcurrentNavigableMap<Integer, String> sub3 = map.subMap(3, false, null, true);

        // --------------------------------------------------------------
        // Assert – verify each sub‑map contains exactly the expected entries
        // --------------------------------------------------------------

        // sub1 expectations
        assertNotNull("sub1 must not be null", sub1);
        assertEquals("sub1 size", 2, sub1.size());
        assertTrue("sub1 must contain key 2", sub1.containsKey(2));
        assertTrue("sub1 must contain key 3", sub1.containsKey(3));
        assertFalse("sub1 must not contain key 4", sub1.containsKey(4));
        assertEquals("value for key 2", "b", sub1.get(2));
        assertEquals("value for key 3", "c", sub1.get(3));

        // sub2 expectations
        assertNotNull("sub2 must not be null", sub2);
        assertEquals("sub2 size", 3, sub2.size());
        assertTrue("sub2 must contain key 1", sub2.containsKey(1));
        assertTrue("sub2 must contain key 2", sub2.containsKey(2));
        assertTrue("sub2 must contain key 3", sub2.containsKey(3));
        assertEquals("value for key 1", "a", sub2.get(1));
        assertEquals("value for key 2", "b", sub2.get(2));
        assertEquals("value for key 3", "c", sub2.get(3));

        // sub3 expectations
        assertNotNull("sub3 must not be null", sub3);
        assertEquals("sub3 size", 2, sub3.size());
        assertTrue("sub3 must contain key 4", sub3.containsKey(4));
        assertTrue("sub3 must contain key 5", sub3.containsKey(5));
        assertFalse("sub3 must not contain key 3", sub3.containsKey(3));
        assertEquals("value for key 4", "d", sub3.get(4));
        assertEquals("value for key 5", "e", sub3.get(5));
    }
}

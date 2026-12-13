package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.concurrent.ConcurrentNavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_headMap_8_SUTest {

    @Test
    public void testHeadMap() {
        // Arrange – create a map with a known ordering
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put("D", 4);

        // Act – obtain a headMap view up to (but not including) "C"
        ConcurrentNavigableMap<String, Integer> head = map.headMap("C");

        // Assert – the view contains only the expected entries
        assertEquals("Head map should contain exactly two entries", 2, head.size());
        assertTrue("Head map should contain key \"A\"", head.containsKey("A"));
        assertTrue("Head map should contain key \"B\"", head.containsKey("B"));
        assertFalse("Head map should not contain key \"C\"", head.containsKey("C"));
        assertFalse("Head map should not contain key \"D\"", head.containsKey("D"));
        assertEquals(Integer.valueOf(1), head.get("A"));
        assertEquals(Integer.valueOf(2), head.get("B"));

        // The view must be backed by the original map – removing an entry from the view removes it from the original
        head.remove("A");
        assertFalse("Original map should no longer contain \"A\" after removal from headMap", map.containsKey("A"));
        assertFalse("Head map should no longer contain \"A\" after removal", head.containsKey("A"));
        assertEquals("Original map size should now be three", 3, map.size());

        // Adding a key that is within the headMap range should affect the original map as well
        head.put("B0", 20); // "B0" is lexicographically less than "C"
        assertTrue("Original map should contain newly added key \"B0\"", map.containsKey("B0"));
        assertEquals(Integer.valueOf(20), map.get("B0"));
        assertEquals(Integer.valueOf(20), head.get("B0"));

        // Verify the behaviour of headMap(null). The implementation of ConcurrentNavigableMapNullSafe
        // treats a null argument as “no upper bound”, i.e., it returns a view of the whole map.
        // Therefore no exception is thrown and the returned map should be backed by the original.
        ConcurrentNavigableMap<String, Integer> headNull = map.headMap(null);
        assertSame("headMap(null) should return a view backed by the original map", map, headNull);
        assertEquals("The view returned by headMap(null) should contain all entries", map.size(), headNull.size());

        // Mutating the view obtained via headMap(null) must affect the original map.
        headNull.remove("B");
        assertFalse("Original map should no longer contain \"B\" after removal via headMap(null)", map.containsKey("B"));
        assertFalse("headMap(null) view should no longer contain \"B\" after removal", headNull.containsKey("B"));
    }
}

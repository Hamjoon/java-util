package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

public class SealableNavigableMap_subMap_29_STest {

    @Test
    public void testSubMap() {
        // Arrange: create a SealableNavigableMap with known ordering
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");

        // Act & Assert: inclusive lower, exclusive upper
        NavigableMap<Integer, String> sub1 = map.subMap(2, true, 4, false);
        assertEquals("SubMap size with [2,4) should be 2", 2, sub1.size());
        assertTrue("SubMap should contain key 2", sub1.containsKey(2));
        assertTrue("SubMap should contain key 3", sub1.containsKey(3));
        assertFalse("SubMap should not contain key 4", sub1.containsKey(4));

        // Act & Assert: exclusive lower, exclusive upper
        NavigableMap<Integer, String> sub2 = map.subMap(2, false, 5, false);
        assertEquals("SubMap size with (2,5) should be 2", 2, sub2.size());
        assertTrue("SubMap should contain key 3", sub2.containsKey(3));
        assertTrue("SubMap should contain key 4", sub2.containsKey(4));
        assertFalse("SubMap should not contain key 2", sub2.containsKey(2));
        assertFalse("SubMap should not contain key 5", sub2.containsKey(5));

        // Act & Assert: inclusive lower, inclusive upper
        NavigableMap<Integer, String> sub3 = map.subMap(2, true, 5, true);
        Set<Integer> expectedKeys = new HashSet<>();
        expectedKeys.add(2); expectedKeys.add(3); expectedKeys.add(4); expectedKeys.add(5);
        assertEquals("SubMap size with [2,5] should be 4", 4, sub3.size());
        assertEquals("SubMap keys should match expected set", expectedKeys, sub3.keySet());

        // Verify that changes in the original map are reflected in the sub‑map view
        map.put(6, "six");
        assertFalse("SubMap should not automatically include key 6 (outside range)", sub3.containsKey(6));

        // Verify that modifications through the sub‑map affect the original map
        sub3.remove(3);
        assertFalse("Original map should no longer contain key 3 after removal via sub‑map", map.containsKey(3));
        assertFalse("SubMap should no longer contain key 3 after removal", sub3.containsKey(3));
    }
}

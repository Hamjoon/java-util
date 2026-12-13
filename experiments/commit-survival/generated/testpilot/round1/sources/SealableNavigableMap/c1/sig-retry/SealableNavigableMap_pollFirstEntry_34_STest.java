package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#pollFirstEntry()}.
 */
public class SealableNavigableMap_pollFirstEntry_34_STest {

    @Test
    public void testPollFirstEntry() {
        // Create a SealableNavigableMap backed by a TreeMap (natural ordering)
        SealableNavigableMap<Integer, String> map =
                new SealableNavigableMap<Integer, String>(new TreeMap<Integer, String>());

        // Populate the map with out‑of‑order keys to verify ordering works
        map.put(2, "b");
        map.put(1, "a");
        map.put(3, "c");

        // Verify the first entry is the smallest key (1)
        Map.Entry<Integer, String> first = map.firstEntry();
        assertNotNull(first);
        assertEquals(Integer.valueOf(1), first.getKey());
        assertEquals("a", first.getValue());

        // pollFirstEntry should remove and return that entry
        Map.Entry<Integer, String> polled = map.pollFirstEntry();
        assertNotNull(polled);
        assertEquals(Integer.valueOf(1), polled.getKey());
        assertEquals("a", polled.getValue());

        // Map size must have decreased and the new first key should be 2
        assertEquals(2, map.size());
        assertEquals(Integer.valueOf(2), map.firstKey());

        // Poll remaining entries to empty the map
        assertNotNull(map.pollFirstEntry()); // removes key 2
        assertNotNull(map.pollFirstEntry()); // removes key 3
        assertEquals(0, map.size());

        // When empty, pollFirstEntry returns null
        assertNull(map.pollFirstEntry());

        // Seal the map and verify that further mutation attempts throw
        ((Sealable) map).seal();
        try {
            map.pollFirstEntry();
            fail("Expected UnsupportedOperationException after sealing the map");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }
    }
}

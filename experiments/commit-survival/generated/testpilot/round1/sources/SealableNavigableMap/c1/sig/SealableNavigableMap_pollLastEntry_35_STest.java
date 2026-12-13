package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.TreeMap;

/**
 * Tests for {@link SealableNavigableMap#pollLastEntry()}.
 */
public class SealableNavigableMap_pollLastEntry_35_STest {

    @Test
    public void testPollLastEntry() {
        // --------------------------------------------------------------------
        // 1. Build a SealableNavigableMap with a few entries.
        // --------------------------------------------------------------------
        SealableNavigableMap<Integer, String> map = new SealableNavigableMap<>(new TreeMap<>());
        map.put(1, "one");
        map.put(3, "three");
        map.put(2, "two");

        // --------------------------------------------------------------------
        // 2. pollLastEntry should return the highest key entry and remove it.
        // --------------------------------------------------------------------
        Map.Entry<Integer, String> last = map.pollLastEntry();

        assertNotNull("pollLastEntry should not return null when map is non‑empty", last);
        assertEquals("The key of the last entry should be the highest key", Integer.valueOf(3), last.getKey());
        assertEquals("The value of the last entry should match the inserted value", "three", last.getValue());

        // The map must now contain only two entries and must no longer contain key 3.
        assertEquals("Map size should be reduced by one after pollLastEntry", 2, map.size());
        assertFalse("Map should no longer contain the removed key", map.containsKey(3));

        // --------------------------------------------------------------------
        // 3. After sealing the map, any mutating operation (including pollLastEntry)
        //    must throw an IllegalStateException.
        // --------------------------------------------------------------------
        map.seal();   // make the map read‑only

        try {
            map.pollLastEntry();
            fail("Expected IllegalStateException when calling pollLastEntry on a sealed map");
        } catch (IllegalStateException e) {
            // Expected path – the map is sealed.
            assertThat(e.getMessage(), Matchers.containsString("sealed"));
        }
    }
}

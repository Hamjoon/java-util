package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollLastEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_SBTest {

    @Test
    public void testPollLastEntry() {
        // Create a null‑safe concurrent navigable map.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // 1. When the map is empty pollLastEntry should return null.
        assertNull("pollLastEntry on empty map must return null", map.pollLastEntry());

        // 2. Populate the map with several entries.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3); // "c" is the greatest key (natural ordering)

        // 3. pollLastEntry should return the entry with the highest key and remove it.
        Map.Entry<String, Integer> entry = map.pollLastEntry();
        assertNotNull("Returned entry must not be null", entry);
        assertEquals("c", entry.getKey());
        assertEquals(Integer.valueOf(3), entry.getValue());
        assertFalse("Key 'c' must have been removed from the map", map.containsKey("c"));

        // 4. Subsequent calls should return the next greatest entries.
        entry = map.pollLastEntry();
        assertEquals("b", entry.getKey());
        assertEquals(Integer.valueOf(2), entry.getValue());

        entry = map.pollLastEntry();
        assertEquals("a", entry.getKey());
        assertEquals(Integer.valueOf(1), entry.getValue());

        // 5. After all entries are removed the map is empty again.
        assertNull("Map should be empty after removing all entries", map.pollLastEntry());
    }
}

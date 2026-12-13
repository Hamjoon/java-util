package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_lastEntry_19_SBTest {

    @Test
    public void testLastEntry() {
        // Create an empty map and verify that lastEntry() returns null.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("lastEntry() should return null for an empty map", map.lastEntry());

        // Populate the map with several entries.
        map.put(10, "ten");
        map.put(5,  "five");
        map.put(20, "twenty");
        map.put(15, "fifteen");

        // Retrieve the last (highest key) entry.
        Map.Entry<Integer, String> last = map.lastEntry();

        // Verify that the entry is not null and corresponds to the highest key (20).
        assertNotNull("lastEntry() should not be null after entries are added", last);
        assertEquals("The key of the last entry should be the highest key (20)", Integer.valueOf(20), last.getKey());
        assertEquals("The value of the last entry should match the inserted value", "twenty", last.getValue());

        // Ensure that the map still contains all entries (i.e., lastEntry() does not remove anything).
        assertEquals("Map size should remain unchanged after calling lastEntry()", 4, map.size());
        assertTrue("Map should still contain the key 20 after lastEntry()", map.containsKey(20));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lastEntry_19_SBTest {

    @Test
    public void testLastEntry() {
        // Create a map with several entries and verify that lastEntry returns the entry
        // with the highest (lexicographically last) key.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("alpha", 1);
        map.put("gamma", 3);
        map.put("beta", 2);

        Map.Entry<String, Integer> last = map.lastEntry();
        assertNotNull("lastEntry should not be null when map has entries", last);
        assertEquals("The key of the last entry should be the highest key", "gamma", last.getKey());
        assertEquals("The value of the last entry should match the inserted value", Integer.valueOf(3), last.getValue());

        // Verify that an empty map returns null for lastEntry (null‑safe behavior).
        ConcurrentNavigableMapNullSafe<String, Integer> empty = new ConcurrentNavigableMapNullSafe<>();
        assertNull("lastEntry should return null for an empty map", empty.lastEntry());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SBTest {

    @Test
    public void testLowerEntry() {
        // Create a null‑safe navigable map backed by a ConcurrentSkipListMap
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<>(new ConcurrentSkipListMap<String, Integer>());

        // Populate the map with three entries
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // lowerEntry for a key that has a predecessor
        Map.Entry<String, Integer> lower = map.lowerEntry("b");
        assertNotNull("lowerEntry(\"b\") should not be null", lower);
        assertEquals("The key of the lower entry should be \"a\"", "a", lower.getKey());
        assertEquals("The value of the lower entry should be 1", Integer.valueOf(1), lower.getValue());

        // lowerEntry for the smallest key – should return null
        assertNull("lowerEntry(\"a\") should be null because there is no smaller key", map.lowerEntry("a"));

        // lowerEntry for a null key – null is treated as the smallest possible key,
        // therefore there is no entry lower than it.
        assertNull("lowerEntry(null) should be null because null is the lowest key", map.lowerEntry(null));
    }
}

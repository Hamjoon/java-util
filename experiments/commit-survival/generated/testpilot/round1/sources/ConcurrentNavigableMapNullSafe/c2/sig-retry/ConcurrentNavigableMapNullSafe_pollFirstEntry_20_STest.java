package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollFirstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_STest {

    @Test
    public void testPollFirstEntry() {
        // Prepare a backing ConcurrentNavigableMap with a known ordering.
        ConcurrentSkipListMap<String, Integer> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put("a", 1);
        backingMap.put("b", 2);
        backingMap.put("c", 3);

        // Wrap the backing map with the null‑safe implementation.
        // Explicit type arguments are required for Java versions that cannot infer them with <>
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backingMap);

        // First poll – should return the entry with the smallest key ("a").
        Map.Entry<String, Integer> first = safeMap.pollFirstEntry();
        assertNotNull("First poll should return a non‑null entry", first);
        assertEquals("Key of first entry should be 'a'", "a", first.getKey());
        assertEquals("Value of first entry should be 1", Integer.valueOf(1), first.getValue());
        // The backing map must no longer contain the removed entry.
        assertFalse("Backing map should no longer contain key 'a'", backingMap.containsKey("a"));

        // Second poll – should return the next smallest key ("b").
        Map.Entry<String, Integer> second = safeMap.pollFirstEntry();
        assertNotNull("Second poll should return a non‑null entry", second);
        assertEquals("Key of second entry should be 'b'", "b", second.getKey());
        assertEquals("Value of second entry should be 2", Integer.valueOf(2), second.getValue());
        assertFalse("Backing map should no longer contain key 'b'", backingMap.containsKey("b"));

        // Third poll – should return the last remaining entry ("c").
        Map.Entry<String, Integer> third = safeMap.pollFirstEntry();
        assertNotNull("Third poll should return a non‑null entry", third);
        assertEquals("Key of third entry should be 'c'", "c", third.getKey());
        assertEquals("Value of third entry should be 3", Integer.valueOf(3), third.getValue());
        assertFalse("Backing map should no longer contain key 'c'", backingMap.containsKey("c"));

        // Fourth poll – map is now empty, should return null.
        Map.Entry<String, Integer> fourth = safeMap.pollFirstEntry();
        assertNull("Polling an empty map should return null", fourth);
    }
}

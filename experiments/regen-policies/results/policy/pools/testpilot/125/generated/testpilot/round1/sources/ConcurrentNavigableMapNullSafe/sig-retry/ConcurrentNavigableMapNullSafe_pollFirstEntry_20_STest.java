package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.NavigableMap;

import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_STest {

    @Test
    public void testPollFirstEntry() {
        // -----------------------------------------------------------------
        // 1. Verify normal behavior with a non‑empty underlying map.
        // -----------------------------------------------------------------
        NavigableMap<String, Integer> backing = new ConcurrentSkipListMap<>();
        backing.put("a", 1);
        backing.put("b", 2);
        backing.put("c", 3);

        // Explicit generic type arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<String, Integer>(backing);

        // First poll – should return the smallest key ("a").
        Map.Entry<String, Integer> first = safeMap.pollFirstEntry();
        assertNotNull("First entry must not be null", first);
        assertEquals("Key of first entry", "a", first.getKey());
        assertEquals("Value of first entry", Integer.valueOf(1), first.getValue());
        assertFalse("Backing map must no longer contain key 'a'", backing.containsKey("a"));
        assertEquals("Backing map size after first poll", 2, backing.size());

        // Second poll – should return the next smallest key ("b").
        Map.Entry<String, Integer> second = safeMap.pollFirstEntry();
        assertNotNull("Second entry must not be null", second);
        assertEquals("Key of second entry", "b", second.getKey());
        assertEquals("Value of second entry", Integer.valueOf(2), second.getValue());
        assertFalse("Backing map must no longer contain key 'b'", backing.containsKey("b"));
        assertEquals("Backing map size after second poll", 1, backing.size());

        // Third poll – should return the last remaining entry ("c").
        Map.Entry<String, Integer> third = safeMap.pollFirstEntry();
        assertNotNull("Third entry must not be null", third);
        assertEquals("Key of third entry", "c", third.getKey());
        assertEquals("Value of third entry", Integer.valueOf(3), third.getValue());
        assertFalse("Backing map must no longer contain key 'c'", backing.containsKey("c"));
        assertEquals("Backing map size after third poll", 0, backing.size());

        // Fourth poll – map is empty, should return null.
        assertNull("Polling an empty map must return null", safeMap.pollFirstEntry());

        // -----------------------------------------------------------------
        // 2. Verify null‑safe behavior when the underlying map is null.
        // -----------------------------------------------------------------
        // The class is designed to be null‑safe; constructing it with a null
        // map should not cause NPEs when pollFirstEntry is invoked.
        ConcurrentNavigableMapNullSafe<String, Integer> nullSafe =
                new ConcurrentNavigableMapNullSafe<String, Integer>(null);
        assertNull("pollFirstEntry on a null‑backed map must return null", nullSafe.pollFirstEntry());
    }
}

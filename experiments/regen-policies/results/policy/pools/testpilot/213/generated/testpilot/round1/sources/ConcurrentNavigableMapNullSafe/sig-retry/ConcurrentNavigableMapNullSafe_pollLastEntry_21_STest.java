package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_pollLastEntry_21_STest {

    @Test
    public void testPollLastEntry() {
        // ----- Setup a non‑empty map -----
        NavigableMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");

        // Explicitly specify generic arguments to avoid type‑inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // ----- First poll: should return the highest entry (key 3) -----
        Map.Entry<Integer, String> first = safeMap.pollLastEntry();
        assertNotNull("First poll should return an entry", first);
        assertEquals(Integer.valueOf(3), first.getKey());
        assertEquals("three", first.getValue());
        assertEquals("Map size should decrease after poll", 2, safeMap.size());

        // ----- Second poll: should return the next highest entry (key 2) -----
        Map.Entry<Integer, String> second = safeMap.pollLastEntry();
        assertNotNull("Second poll should return an entry", second);
        assertEquals(Integer.valueOf(2), second.getKey());
        assertEquals("two", second.getValue());
        assertEquals("Map size should decrease after second poll", 1, safeMap.size());

        // ----- Third poll: should return the remaining entry (key 1) -----
        Map.Entry<Integer, String> third = safeMap.pollLastEntry();
        assertNotNull("Third poll should return the last entry", third);
        assertEquals(Integer.valueOf(1), third.getKey());
        assertEquals("one", third.getValue());
        assertTrue("Map should be empty after removing all entries", safeMap.isEmpty());

        // ----- Fourth poll: map is empty, should return null -----
        assertNull("Polling an empty map should return null", safeMap.pollLastEntry());

        // ----- Null‑safe behavior: construct with a null backing map -----
        ConcurrentNavigableMapNullSafe<Integer, String> nullSafeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        assertNull("pollLastEntry on a null‑backed map should return null", nullSafeMap.pollLastEntry());
    }
}

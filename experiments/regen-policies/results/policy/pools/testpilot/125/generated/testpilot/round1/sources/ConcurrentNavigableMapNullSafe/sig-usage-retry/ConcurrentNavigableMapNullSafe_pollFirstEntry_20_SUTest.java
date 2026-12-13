package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollFirstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SUTest {

    @Test
    public void testPollFirstEntry() {
        // Arrange: create a backing map with a known order
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(2, "two");
        backing.put(1, "one");
        backing.put(3, "three");

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert: first poll should return the smallest key (1)
        Map.Entry<Integer, String> first = safeMap.pollFirstEntry();
        assertNotNull("First entry should not be null", first);
        assertEquals(Integer.valueOf(1), first.getKey());
        assertEquals("one", first.getValue());
        assertFalse("Backing map should no longer contain key 1", backing.containsKey(1));
        assertEquals(2, backing.size());

        // Second poll should return key 2
        Map.Entry<Integer, String> second = safeMap.pollFirstEntry();
        assertNotNull("Second entry should not be null", second);
        assertEquals(Integer.valueOf(2), second.getKey());
        assertEquals("two", second.getValue());
        assertFalse("Backing map should no longer contain key 2", backing.containsKey(2));
        assertEquals(1, backing.size());

        // Third poll should return key 3
        Map.Entry<Integer, String> third = safeMap.pollFirstEntry();
        assertNotNull("Third entry should not be null", third);
        assertEquals(Integer.valueOf(3), third.getKey());
        assertEquals("three", third.getValue());
        assertFalse("Backing map should no longer contain key 3", backing.containsKey(3));
        assertEquals(0, backing.size());

        // Fourth poll on an empty map should return null
        Map.Entry<Integer, String> fourth = safeMap.pollFirstEntry();
        assertNull("Polling an empty map should return null", fourth);
    }
}

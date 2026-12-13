package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#pollFirstEntry()}.
 */
public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_STest {

    @Test
    public void testPollFirstEntry() {
        // Arrange – create a real NavigableMap with a known ordering
        NavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(2, "b");
        backingMap.put(1, "a");   // smallest key

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Act – poll the first entry
        Map.Entry<Integer, String> first = safeMap.pollFirstEntry();

        // Assert – the returned entry is the smallest one and has been removed
        assertNotNull("pollFirstEntry should return the first entry", first);
        assertEquals("Key of the first entry should be 1", Integer.valueOf(1), first.getKey());
        assertEquals("Value of the first entry should be \"a\"", "a", first.getValue());

        // The map should now contain only the second entry
        assertEquals("Map should contain exactly one entry after first poll", 1, safeMap.size());
        assertEquals("The remaining first key should be 2", Integer.valueOf(2), safeMap.firstKey());

        // Act – poll the remaining entry
        Map.Entry<Integer, String> second = safeMap.pollFirstEntry();

        // Assert – second entry is correct and map becomes empty
        assertNotNull("Second poll should return the remaining entry", second);
        assertEquals("Key of the second entry should be 2", Integer.valueOf(2), second.getKey());
        assertEquals("Value of the second entry should be \"b\"", "b", second.getValue());
        assertEquals("Map should be empty after second poll", 0, safeMap.size());

        // Act – poll on an empty map
        Map.Entry<Integer, String> none = safeMap.pollFirstEntry();

        // Assert – null is returned when the map is empty
        assertNull("pollFirstEntry on an empty map should return null", none);
    }
}

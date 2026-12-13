package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests the {@code pollFirstEntry()} method of {@link ConcurrentNavigableMapNullSafe}.
 */
public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SBUTest {

    @Test
    public void testPollFirstEntry() {
        // Create a map and insert entries in non‑sorted order.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("b", 2);
        map.put("a", 1);
        map.put("c", null); // null values are allowed

        // 1️⃣  First poll – should return the entry with the smallest key ("a").
        Map.Entry<String, Integer> first = map.pollFirstEntry();
        assertNotNull("First polled entry must not be null", first);
        assertEquals("First key should be 'a'", "a", first.getKey());
        assertEquals("First value should be 1", Integer.valueOf(1), first.getValue());
        assertFalse("Map must no longer contain key 'a' after poll", map.containsKey("a"));

        // 2️⃣  Second poll – next smallest key ("b").
        Map.Entry<String, Integer> second = map.pollFirstEntry();
        assertNotNull("Second polled entry must not be null", second);
        assertEquals("Second key should be 'b'", "b", second.getKey());
        assertEquals("Second value should be 2", Integer.valueOf(2), second.getValue());
        assertFalse("Map must no longer contain key 'b' after poll", map.containsKey("b"));

        // 3️⃣  Third poll – remaining key ("c") with a null value.
        Map.Entry<String, Integer> third = map.pollFirstEntry();
        assertNotNull("Third polled entry must not be null", third);
        assertEquals("Third key should be 'c'", "c", third.getKey());
        assertNull("Value for key 'c' should be null", third.getValue());
        assertFalse("Map must no longer contain key 'c' after poll", map.containsKey("c"));

        // 4️⃣  Fourth poll – map is empty, should return null.
        Map.Entry<String, Integer> fourth = map.pollFirstEntry();
        assertNull("Polling an empty map must return null", fourth);
    }
}

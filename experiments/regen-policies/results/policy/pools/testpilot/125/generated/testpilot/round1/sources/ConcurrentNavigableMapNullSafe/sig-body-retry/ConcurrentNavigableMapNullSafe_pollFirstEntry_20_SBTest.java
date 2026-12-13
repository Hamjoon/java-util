package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;

public class ConcurrentNavigableMapNullSafe_pollFirstEntry_20_SBTest {

    @Test
    public void testPollFirstEntry() {
        // Prepare a non‑empty underlying map
        ConcurrentSkipListMap<String, Integer> internal = new ConcurrentSkipListMap<>();
        internal.put("a", 1);
        internal.put("b", 2);
        internal.put("c", 3);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableMapNullSafe<String, Integer> wrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(internal);

        // First poll – should return the smallest key ("a")
        Map.Entry<String, Integer> e1 = wrapper.pollFirstEntry();
        assertNotNull("First entry should not be null", e1);
        assertEquals("First key should be 'a'", "a", e1.getKey());
        assertEquals("First value should be 1", Integer.valueOf(1), e1.getValue());
        assertFalse("Key 'a' must have been removed", wrapper.containsKey("a"));
        assertTrue("Key 'b' must still be present", wrapper.containsKey("b"));
        assertTrue("Key 'c' must still be present", wrapper.containsKey("c"));

        // Second poll – should return the next key ("b")
        Map.Entry<String, Integer> e2 = wrapper.pollFirstEntry();
        assertNotNull("Second entry should not be null", e2);
        assertEquals("Second key should be 'b'", "b", e2.getKey());
        assertEquals("Second value should be 2", Integer.valueOf(2), e2.getValue());

        // Third poll – should return the last key ("c")
        Map.Entry<String, Integer> e3 = wrapper.pollFirstEntry();
        assertNotNull("Third entry should not be null", e3);
        assertEquals("Third key should be 'c'", "c", e3.getKey());
        assertEquals("Third value should be 3", Integer.valueOf(3), e3.getValue());

        // Map is now empty – further poll must return null
        assertNull("Polling an empty map should return null", wrapper.pollFirstEntry());

        // Verify that polling an initially empty map also returns null
        ConcurrentSkipListMap<String, Integer> emptyInternal = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> emptyWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(emptyInternal);
        assertNull("Polling an initially empty map should return null", emptyWrapper.pollFirstEntry());
    }
}

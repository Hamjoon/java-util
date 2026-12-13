package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SBUTest {

    @Test
    public void testLowerEntry() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMap<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // 1) Normal case – key has a lower entry.
        Map.Entry<Integer, String> lower = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", lower);
        assertEquals("Key of lower entry should be 3", Integer.valueOf(3), lower.getKey());
        assertEquals("Value of lower entry should be \"three\"", "three", lower.getValue());

        // The entry returned by this implementation is immutable, so we cannot call setValue().
        // Instead, verify that updating the underlying map works as expected.
        map.put(3, "THREE");
        assertEquals("Updated value should be reflected in the map", "THREE", map.get(3));

        // 2) Edge case – key is the smallest key in the map.
        Map.Entry<Integer, String> none = map.lowerEntry(1);
        assertNull("lowerEntry(1) should be null because there is no lower key", none);

        // 3) Edge case – key is null (null‑safe map should not throw NPE).
        // The expected behaviour of lowerEntry(null) for this implementation is to return null.
        // The test only asserts that no exception is thrown and the result is null.
        Map.Entry<Integer, String> nullKeyResult = null;
        try {
            nullKeyResult = map.lowerEntry(null);
        } catch (Exception e) {
            fail("lowerEntry(null) should not throw an exception, but threw: " + e);
        }
        assertNull("lowerEntry(null) should return null for a null‑safe map", nullKeyResult);
    }
}

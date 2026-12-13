package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentNavigableMapNullSafe_lowerKey_11_SBTest {

    @Test
    public void testLowerKey() {
        // Create an empty map and verify lowerKey returns null for any key
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        assertNull("lowerKey on empty map should be null", map.lowerKey("any"));

        // Populate the map with a few entries (no null key yet)
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Standard lowerKey behaviour
        assertEquals("lowerKey('b') should be 'a'", "a", map.lowerKey("b"));
        assertEquals("lowerKey('c') should be 'b'", "b", map.lowerKey("c"));
        assertNull("lowerKey('a') should be null (no smaller key)", map.lowerKey("a"));
        assertEquals("lowerKey('d') (non‑existent greater key) should be 'c'", "c", map.lowerKey("d"));

        // Insert a null key – the wrapper should accept it safely
        map.put(null, 0);
        assertTrue("Map should contain a null key after insertion", map.containsKey(null));

        // With a null key present, lowerKey for the smallest non‑null key should return null (the null key)
        assertNull("lowerKey('a') should return the null key (represented as null)", map.lowerKey("a"));

        // lowerKey for null itself should return the greatest existing key because the
        // null sentinel is treated as greater than any non‑null key in this implementation.
        assertEquals("lowerKey(null) should be the greatest key ('c')", "c", map.lowerKey(null));

        // Other keys remain unaffected
        assertEquals("lowerKey('b') should still be 'a'", "a", map.lowerKey("b"));
        assertEquals("lowerKey('c') should still be 'b'", "b", map.lowerKey("c"));
    }
}

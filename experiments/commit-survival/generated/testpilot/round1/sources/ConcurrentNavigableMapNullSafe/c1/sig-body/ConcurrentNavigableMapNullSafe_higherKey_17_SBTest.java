package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_SBTest {

    @Test
    public void testHigherKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();

        // Insert a null key and a few regular keys.
        map.put(null, 0);
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Verify that higherKey works for a null key (should be the smallest non‑null key).
        assertEquals("a", map.higherKey(null));

        // Verify normal ordering.
        assertEquals("b", map.higherKey("a"));
        assertEquals("c", map.higherKey("b"));
        assertNull(map.higherKey("c"));

        // Verify that a key that is not present still yields the correct higher key.
        assertEquals("b", map.higherKey("aa")); // "aa" lies between "a" and "b"

        // Remove an intermediate key and ensure the higherKey result updates accordingly.
        map.remove("b");
        assertEquals("c", map.higherKey("a"));
        assertNull(map.higherKey("c"));

        // Edge case: empty map should return null for any key.
        map.clear();
        assertNull(map.higherKey(null));
        assertNull(map.higherKey("any"));
    }
}

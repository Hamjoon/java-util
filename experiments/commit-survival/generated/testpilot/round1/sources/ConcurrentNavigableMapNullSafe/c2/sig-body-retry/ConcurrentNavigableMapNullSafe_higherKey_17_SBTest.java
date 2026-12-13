package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_SBTest {

    @Test
    public void testHigherKey() {
        // Create a null‑safe concurrent navigable map and populate it with a null key and several String keys.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(null, 1);
        map.put("a", 2);
        map.put("b", 3);
        map.put("c", 4);

        // higherKey(null) should return null because a null key cannot be ordered.
        assertNull(map.higherKey(null));

        // higherKey for existing keys should return the next key in natural order.
        assertEquals("b", map.higherKey("a"));
        assertEquals("c", map.higherKey("b"));
        // The highest key has no higher key, so null is expected.
        assertNull(map.higherKey("c"));

        // Verify behavior when the map does not contain a null key.
        ConcurrentNavigableMapNullSafe<String, Integer> mapNoNull = new ConcurrentNavigableMapNullSafe<>();
        mapNoNull.put("x", 10);
        mapNoNull.put("y", 20);
        mapNoNull.put("z", 30);

        assertEquals("y", mapNoNull.higherKey("x"));
        assertEquals("z", mapNoNull.higherKey("y"));
        assertNull(mapNoNull.higherKey("z"));
    }
}

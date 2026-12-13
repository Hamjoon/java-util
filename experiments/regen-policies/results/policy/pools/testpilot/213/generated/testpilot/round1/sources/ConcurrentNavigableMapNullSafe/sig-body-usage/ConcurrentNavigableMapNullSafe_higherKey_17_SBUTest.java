package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_SBUTest {

    @Test
    public void testHigherKey() {
        // Create a null‑safe concurrent navigable map and populate it with ordered keys.
        ConcurrentNavigableMap<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // Normal case: key present in the map.
        assertEquals("b", map.higherKey("a"));
        assertEquals("c", map.higherKey("b"));
        // No higher key exists for the greatest element.
        assertNull(map.higherKey("c"));

        // Key not present but falls between existing keys.
        assertEquals("b", map.higherKey("aa"));   // "aa" is between "a" and "b"
        assertEquals("c", map.higherKey("bb"));   // "bb" is between "b" and "c"

        // Key greater than any existing key returns null.
        assertNull(map.higherKey("z"));

        // Null handling: the wrapper should treat a null key as the smallest possible key.
        // Therefore the least key greater than null is the first key in the map.
        assertEquals("a", map.higherKey(null));

        // Verify that the map still behaves correctly after a null query.
        assertEquals("b", map.higherKey("a")); // repeat to ensure state is unchanged
    }
}

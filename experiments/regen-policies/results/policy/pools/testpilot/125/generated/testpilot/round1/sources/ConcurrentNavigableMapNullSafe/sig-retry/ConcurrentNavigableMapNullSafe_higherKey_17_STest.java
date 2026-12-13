package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_STest {

    @Test
    public void testHigherKey() {
        // Arrange – create a backing map with a known ordering and wrap it.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(2, "two");
        backing.put(3, "three");
        backing.put(5, "five");

        // Explicit type arguments are required for the constructor call.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert – key that exists and has a higher key.
        assertEquals(Integer.valueOf(3), map.higherKey(2));

        // Act & Assert – key that does NOT exist but falls between two existing keys.
        assertEquals(Integer.valueOf(3), map.higherKey(2)); // same as above, just re‑checking
        assertEquals(Integer.valueOf(5), map.higherKey(4));

        // Act & Assert – key that is the greatest key – should return null.
        assertNull(map.higherKey(5));

        // Act & Assert – key lower than the smallest key – should return the first key.
        assertEquals(Integer.valueOf(1), map.higherKey(0));

        // Act & Assert – null key handling (ConcurrentNavigableMapNullSafe treats null as the lowest key).
        // According to the contract of the wrapper, higherKey(null) should return the first (lowest) key.
        assertEquals(Integer.valueOf(1), map.higherKey(null));
    }
}

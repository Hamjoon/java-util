package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#floorKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_floorKey_13_STest {

    @Test
    public void testFloorKey() {
        // Arrange: create a backing ConcurrentNavigableMap and wrap it with the null‑safe wrapper.
        ConcurrentSkipListMap<Integer, String> backing = new ConcurrentSkipListMap<>();
        backing.put(1, "one");
        backing.put(3, "three");
        backing.put(5, "five");

        // Explicitly specify the generic type arguments for the wrapper to avoid inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backing);

        // Act & Assert: exact match
        assertEquals(Integer.valueOf(3), safeMap.floorKey(3));

        // Act & Assert: key between existing entries (4 → floor is 3)
        assertEquals(Integer.valueOf(3), safeMap.floorKey(4));

        // Act & Assert: key lower than the smallest entry (0 → no floor)
        assertNull(safeMap.floorKey(0));

        // Act & Assert: null key should be handled safely (return null, not NPE)
        assertNull(safeMap.floorKey(null));
    }
}

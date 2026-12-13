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
        // Arrange: create a concrete ConcurrentNavigableMap and wrap it with the null‑safe wrapper.
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Explicitly specify the generic arguments for the wrapper to avoid diamond inference issues.
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Act & Assert: normal higherKey behavior.
        assertEquals("higherKey(2) should return 3", Integer.valueOf(3), map.higherKey(2));

        // Act & Assert: when there is no higher key the method must return null.
        assertNull("higherKey(3) should return null because 3 is the greatest key", map.higherKey(3));

        // Act & Assert: null‑safe contract – a null argument must not throw and must return null.
        assertNull("higherKey(null) should return null (null‑safe)", map.higherKey(null));
    }
}

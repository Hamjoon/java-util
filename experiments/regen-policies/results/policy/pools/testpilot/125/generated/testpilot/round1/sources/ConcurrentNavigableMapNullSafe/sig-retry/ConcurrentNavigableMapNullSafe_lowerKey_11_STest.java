package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerKey_11_STest {

    @Test
    public void testLowerKey() {
        // Arrange: create a thread‑safe navigable map and wrap it with the null‑safe decorator
        ConcurrentSkipListMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(3, "three");
        backingMap.put(5, "five");

        // Explicit generic type arguments to avoid diamond inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> map =
                new ConcurrentNavigableMapNullSafe<Integer, String>(backingMap);

        // Act & Assert: normal lowerKey behavior
        assertEquals("lowerKey(3) should return 1", Integer.valueOf(1), map.lowerKey(3));
        assertEquals("lowerKey(4) should return 3", Integer.valueOf(3), map.lowerKey(4));
        assertNull("lowerKey(1) should return null because there is no smaller key", map.lowerKey(1));

        // Act & Assert: null‑safe behavior – passing null must not throw and must return null
        assertNull("lowerKey(null) should return null (null‑safe)", map.lowerKey(null));
    }
}

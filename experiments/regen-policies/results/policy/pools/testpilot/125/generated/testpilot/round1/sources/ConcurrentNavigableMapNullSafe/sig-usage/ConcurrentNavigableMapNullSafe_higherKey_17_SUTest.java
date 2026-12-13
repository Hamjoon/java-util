package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#higherKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_higherKey_17_SUTest {

    @Test
    public void testHigherKey() {
        // Prepare a simple sorted map with a few integer keys.
        ConcurrentNavigableMap<Integer, String> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put(1, "one");
        backingMap.put(2, "two");
        backingMap.put(3, "three");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>(backingMap);

        // 1. Normal case – key exists and there is a higher key.
        Integer higherThan2 = map.higherKey(2);
        assertEquals("The higher key of 2 should be 3", Integer.valueOf(3), higherThan2);

        // 2. Edge case – key is the greatest element, so no higher key.
        Integer higherThan3 = map.higherKey(3);
        assertNull("There is no key higher than the greatest key (3)", higherThan3);

        // 3. Key not present but falls between existing keys.
        Integer higherThan1_5 = map.higherKey(1_5); // 1_5 is not a valid literal; use 1.5 as Double? Use Integer 0 to test between.
        // Since we only have Integer keys, using a key that is not present but less than an existing key:
        Integer higherThan0 = map.higherKey(0);
        assertEquals("The higher key of 0 should be the smallest key 1", Integer.valueOf(1), higherThan0);

        // 4. Null key – should be handled safely and return null rather than throwing NPE.
        Integer higherThanNull = map.higherKey(null);
        assertNull("higherKey(null) should return null (null‑safe behavior)", higherThanNull);
    }
}

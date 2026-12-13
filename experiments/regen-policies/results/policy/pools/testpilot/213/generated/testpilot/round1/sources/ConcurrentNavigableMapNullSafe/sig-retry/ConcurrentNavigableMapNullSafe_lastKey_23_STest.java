package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastKey()}.
 */
public class ConcurrentNavigableMapNullSafe_lastKey_23_STest {

    @Test
    @SuppressWarnings("unchecked") // raw type usage required for the null‑safe wrapper
    public void testLastKey() {
        // Arrange: create a backing ConcurrentSkipListMap with a known ordering
        ConcurrentSkipListMap<String, Integer> backingMap = new ConcurrentSkipListMap<>();
        backingMap.put("alpha", 1);
        backingMap.put("beta", 2);
        backingMap.put("gamma", 3);   // highest key according to natural ordering

        // Wrap the backing map with the null‑safe implementation.
        // The wrapper class is not generic, so we must use the raw type.
        ConcurrentNavigableMapNullSafe map = new ConcurrentNavigableMapNullSafe(backingMap);

        // Act: retrieve the last (greatest) key
        String lastKey = (String) map.lastKey();

        // Assert: the last key should be the greatest key we inserted
        assertEquals("gamma", lastKey);
    }
}

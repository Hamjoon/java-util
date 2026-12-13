package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstKey()}.
 */
public class ConcurrentNavigableMapNullSafe_firstKey_22_STest {

    @Test
    public void testFirstKey() {
        // Scenario 1: map contains entries – should return the smallest key.
        ConcurrentSkipListMap<Integer, String> populated = new ConcurrentSkipListMap<>();
        populated.put(5, "five");
        populated.put(2, "two");
        populated.put(9, "nine");
        ConcurrentNavigableMapNullSafe<Integer, String> safePopulated =
                new ConcurrentNavigableMapNullSafe<Integer, String>(populated);
        assertEquals("The smallest key should be 2", Integer.valueOf(2), safePopulated.firstKey());

        // Scenario 2: map is empty – the null‑safe wrapper should return null instead of throwing.
        ConcurrentSkipListMap<Integer, String> empty = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> safeEmpty =
                new ConcurrentNavigableMapNullSafe<Integer, String>(empty);
        assertNull("firstKey() should return null for an empty map", safeEmpty.firstKey());
    }
}

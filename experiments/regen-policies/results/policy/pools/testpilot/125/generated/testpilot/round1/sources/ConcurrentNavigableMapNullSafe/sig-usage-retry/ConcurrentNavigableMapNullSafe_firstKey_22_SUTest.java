package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstKey()}.
 */
public class ConcurrentNavigableMapNullSafe_firstKey_22_SUTest {

    @Test
    public void testFirstKey() {
        // ----- non‑empty map -------------------------------------------------
        ConcurrentNavigableMap<Integer, String> base = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic arguments for the constructor to avoid type‑inference issues
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        map.put(5, "five");
        map.put(2, "two");
        map.put(9, "nine");

        // The smallest key should be returned.
        assertEquals(Integer.valueOf(2), map.firstKey());

        // ----- empty map -----------------------------------------------------
        ConcurrentNavigableMap<Integer, String> emptyBase = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptyMap = new ConcurrentNavigableMapNullSafe<Integer, String>(emptyBase);

        try {
            emptyMap.firstKey();
            fail("Expected NoSuchElementException when calling firstKey() on an empty map");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes.
        }
    }
}

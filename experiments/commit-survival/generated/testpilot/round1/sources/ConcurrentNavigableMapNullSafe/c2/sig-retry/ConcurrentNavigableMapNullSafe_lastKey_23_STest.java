package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lastKey()}.
 */
public class ConcurrentNavigableMapNullSafe_lastKey_23_STest {

    @Test
    public void testLastKey() {
        // ----- non‑empty map: should return the highest key -----
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<String, Integer>(
                new ConcurrentSkipListMap<String, Integer>()
        );
        map.put("a", 1);
        map.put("c", 3);
        map.put("b", 2);

        // The natural ordering of String makes "c" the last key.
        assertEquals("c", map.lastKey());

        // ----- empty map: should throw NoSuchElementException -----
        ConcurrentNavigableMapNullSafe<String, Integer> emptyMap = new ConcurrentNavigableMapNullSafe<String, Integer>(
                new ConcurrentSkipListMap<String, Integer>()
        );

        try {
            emptyMap.lastKey();
            fail("Expected NoSuchElementException for empty map");
        } catch (NoSuchElementException expected) {
            // expected exception – test passes
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#firstKey()}.
 */
public class ConcurrentNavigableMapNullSafe_firstKey_22_STest {

    @Test
    public void testFirstKey() {
        // Create an underlying concurrent navigable map and wrap it with the null‑safe wrapper.
        ConcurrentNavigableMap<String, Integer> underlying = new ConcurrentSkipListMap<>();
        // Explicitly specify the generic type arguments to avoid inference issues.
        ConcurrentNavigableMapNullSafe<String, Integer> map =
                new ConcurrentNavigableMapNullSafe<String, Integer>(underlying);

        // 1. When the map is empty the null‑safe implementation should return null
        //    (instead of throwing NoSuchElementException as the JDK implementation does).
        assertNull("firstKey() should return null for an empty map", map.firstKey());

        // 2. Populate the map with several entries.
        underlying.put("b", 2);
        underlying.put("a", 1);
        underlying.put("c", 3);

        // 3. The first (lowest) key according to natural ordering should be "a".
        assertEquals("firstKey() should return the smallest key according to natural ordering",
                     "a", map.firstKey());
    }
}

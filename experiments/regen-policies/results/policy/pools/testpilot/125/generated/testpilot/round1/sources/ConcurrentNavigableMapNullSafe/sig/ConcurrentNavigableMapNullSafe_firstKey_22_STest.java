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
        // ----- non‑empty map -------------------------------------------------
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(5, "five");
        base.put(1, "one");
        base.put(3, "three");

        ConcurrentNavigableMapNullSafe<Integer, String> wrapper = new ConcurrentNavigableMapNullSafe<>(base);

        // The smallest key in the underlying map is 1
        Integer first = wrapper.firstKey();
        assertEquals("The firstKey() should return the smallest key present", Integer.valueOf(1), first);

        // ----- empty map -----------------------------------------------------
        ConcurrentSkipListMap<Integer, String> emptyBase = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<Integer, String> emptyWrapper = new ConcurrentNavigableMapNullSafe<>(emptyBase);

        // For an empty map the null‑safe implementation returns null instead of throwing
        assertNull("firstKey() on an empty map should return null", emptyWrapper.firstKey());
    }
}

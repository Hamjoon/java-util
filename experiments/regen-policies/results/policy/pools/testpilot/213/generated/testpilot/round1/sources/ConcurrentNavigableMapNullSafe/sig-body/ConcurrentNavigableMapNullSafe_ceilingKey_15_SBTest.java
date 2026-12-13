package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#ceilingKey(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_ceilingKey_15_SBTest {

    @Test
    public void testCeilingKey() {
        // Create a null‑safe concurrent navigable map and populate it.
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>();
        map.put("a", 1);
        map.put("c", 3);
        map.put("e", 5);
        map.put(null, 0);   // null key is allowed by the wrapper

        // 1. Exact match – should return the same key.
        assertEquals("a", map.ceilingKey("a"));

        // 2. Key between existing entries – should return the next higher key.
        assertEquals("c", map.ceilingKey("b"));

        // 3. Key greater than any entry – should return null.
        assertNull(map.ceilingKey("z"));

        // 4. Null key present – ceilingKey(null) must return the null key itself.
        assertNull(map.ceilingKey(null));

        // 5. Null key absent – remove the null entry and verify behavior.
        map.remove(null);
        // With null removed, the smallest key is "a".  ceilingKey(null) should now return "a".
        assertEquals("a", map.ceilingKey(null));

        // 6. Empty string (which sorts before "a") – should return the first key.
        assertEquals("a", map.ceilingKey(""));

        // 7. Key just before the last entry – should return the last key.
        assertEquals("e", map.ceilingKey("d"));
    }
}

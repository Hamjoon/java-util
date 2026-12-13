package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_4_STest {

    @Test
    public void testSubMap() {
        // ----- Normal (non‑null) underlying map -----
        ConcurrentSkipListMap<Integer, String> base = new ConcurrentSkipListMap<>();
        base.put(1, "one");
        base.put(2, "two");
        base.put(3, "three");
        base.put(4, "four");

        // Explicit generic type arguments are required for the constructor
        ConcurrentNavigableMapNullSafe<Integer, String> safe =
                new ConcurrentNavigableMapNullSafe<Integer, String>(base);

        // fromInclusive = true, toInclusive = false  => keys 2 and 3
        NavigableMap<Integer, String> subInclusiveExclusive = safe.subMap(2, true, 4, false);
        assertEquals("Expected two entries", 2, subInclusiveExclusive.size());
        assertTrue("Should contain key 2", subInclusiveExclusive.containsKey(2));
        assertTrue("Should contain key 3", subInclusiveExclusive.containsKey(3));
        assertFalse("Should not contain key 4", subInclusiveExclusive.containsKey(4));

        // fromInclusive = false, toInclusive = true  => keys 3 and 4
        NavigableMap<Integer, String> subExclusiveInclusive = safe.subMap(2, false, 4, true);
        assertEquals("Expected two entries", 2, subExclusiveInclusive.size());
        assertTrue("Should contain key 3", subExclusiveInclusive.containsKey(3));
        assertTrue("Should contain key 4", subExclusiveInclusive.containsKey(4));
        assertFalse("Should not contain key 2", subExclusiveInclusive.containsKey(2));

        // ----- Null underlying map (null‑safe behavior) -----
        ConcurrentNavigableMapNullSafe<Integer, String> safeNull =
                new ConcurrentNavigableMapNullSafe<Integer, String>(null);
        NavigableMap<Integer, String> subFromNull = safeNull.subMap(1, true, 2, true);
        assertNotNull("subMap should never be null even when underlying map is null", subFromNull);
        assertTrue("subMap from a null underlying map should be empty", subFromNull.isEmpty());
    }
}

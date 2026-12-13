package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object, boolean)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_6_SBTest {

    @Test
    public void testTailMap() {
        // Create a plain ConcurrentSkipListMap (does NOT allow null keys)
        ConcurrentNavigableMap<Integer, String> internal = new ConcurrentSkipListMap<>();

        // Wrap it with the null‑safe implementation (no custom comparator)
        // Explicit generic type arguments are required to avoid type‑inference errors.
        ConcurrentNavigableMapNullSafe<Integer, String> safeMap =
                new ConcurrentNavigableMapNullSafe<Integer, String>(internal, null);

        // Populate the map – the wrapper should allow a null key
        safeMap.put(null, "nullVal");
        safeMap.put(1, "one");
        safeMap.put(2, "two");
        safeMap.put(3, "three");

        // ---- tailMap(null, true) : should include the null key and everything after it ----
        ConcurrentNavigableMap<Integer, String> tailInclusiveNull =
                safeMap.tailMap(null, true);
        assertThat(tailInclusiveNull.size(), Matchers.is(4));
        assertTrue(tailInclusiveNull.containsKey(null));
        assertThat(tailInclusiveNull.firstKey(), Matchers.nullValue());

        // ---- tailMap(null, false) : should exclude the null key ----
        ConcurrentNavigableMap<Integer, String> tailExclusiveNull =
                safeMap.tailMap(null, false);
        assertThat(tailExclusiveNull.size(), Matchers.is(3));
        assertFalse(tailExclusiveNull.containsKey(null));
        assertThat(tailExclusiveNull.firstKey(), Matchers.is(1));

        // ---- tailMap(2, true) : should contain 2 and 3 ----
        ConcurrentNavigableMap<Integer, String> tailFrom2Inc =
                safeMap.tailMap(2, true);
        assertThat(tailFrom2Inc.size(), Matchers.is(2));
        assertTrue(tailFrom2Inc.containsKey(2));
        assertTrue(tailFrom2Inc.containsKey(3));
        assertThat(tailFrom2Inc.firstKey(), Matchers.is(2));

        // ---- tailMap(2, false) : should contain only 3 ----
        ConcurrentNavigableMap<Integer, String> tailFrom2Exc =
                safeMap.tailMap(2, false);
        assertThat(tailFrom2Exc.size(), Matchers.is(1));
        assertFalse(tailFrom2Exc.containsKey(2));
        assertTrue(tailFrom2Exc.containsKey(3));
        assertThat(tailFrom2Exc.firstKey(), Matchers.is(3));

        // Verify that the returned map is also a ConcurrentNavigableMapNullSafe
        assertTrue(tailInclusiveNull instanceof ConcurrentNavigableMapNullSafe);
        assertTrue(tailExclusiveNull instanceof ConcurrentNavigableMapNullSafe);
        assertTrue(tailFrom2Inc instanceof ConcurrentNavigableMapNullSafe);
        assertTrue(tailFrom2Exc instanceof ConcurrentNavigableMapNullSafe);

        // Mutations on the tail map must be reflected in the original map
        tailFrom2Inc.remove(2);
        assertFalse(safeMap.containsKey(2));
        assertThat(safeMap.size(), Matchers.is(3)); // null,1,3 remain
    }
}

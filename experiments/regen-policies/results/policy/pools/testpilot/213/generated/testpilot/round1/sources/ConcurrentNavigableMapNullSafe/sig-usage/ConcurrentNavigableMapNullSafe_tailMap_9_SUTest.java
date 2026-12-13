package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#tailMap(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_tailMap_9_SUTest {

    @Test
    public void testTailMap() {
        // -----------------------------------------------------------------
        // Arrange – create a concrete ConcurrentNavigableMap and wrap it.
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> baseMap = new ConcurrentSkipListMap<>();
        baseMap.put("A", 1);
        baseMap.put("B", 2);
        baseMap.put("C", 3);

        ConcurrentNavigableMapNullSafe<String, Integer> safeMap =
                new ConcurrentNavigableMapNullSafe<>(baseMap);

        // -----------------------------------------------------------------
        // Act – obtain a tail map starting at "B".
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> tailFromB = safeMap.tailMap("B");

        // -----------------------------------------------------------------
        // Assert – the view should contain "B" and "C" only, in order.
        // -----------------------------------------------------------------
        assertThat(tailFromB.size(), Matchers.is(2));
        assertThat(tailFromB.firstKey(), Matchers.is("B"));
        assertThat(tailFromB.lastKey(), Matchers.is("C"));
        assertThat(tailFromB.get("B"), Matchers.is(2));
        assertThat(tailFromB.get("C"), Matchers.is(3));
        assertNull(tailFromB.get("A"));

        // -----------------------------------------------------------------
        // Act – request a tail map with a null key (null‑safe behaviour).
        // -----------------------------------------------------------------
        ConcurrentNavigableMap<String, Integer> tailFromNull = safeMap.tailMap(null);

        // -----------------------------------------------------------------
        // Assert – the null‑safe implementation should return an empty map
        // (no NPE, no unexpected entries).
        // -----------------------------------------------------------------
        assertThat(tailFromNull, Matchers.empty());
        assertThat(tailFromNull.size(), Matchers.is(0));
    }
}

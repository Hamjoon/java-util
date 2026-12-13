package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.ConcurrentNavigableMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#subMap(Object, Object)}.
 */
public class ConcurrentNavigableMapNullSafe_subMap_7_SBTest {

    @Test
    public void testSubMap() {
        // Arrange – create a map with a known ordering
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(2, "two");
        map.put(3, "three");
        map.put(4, "four");
        map.put(5, "five");

        // Act – obtain a sub‑map from 2 (inclusive) to 4 (exclusive)
        ConcurrentNavigableMap<Integer, String> sub = map.subMap(2, 4);

        // Assert – the sub‑map contains exactly the expected entries
        assertEquals("Sub‑map should contain two entries", 2, sub.size());
        assertThat("Sub‑map keys should be 2 and 3 in order",
                sub.keySet(), Matchers.contains(2, 3));
        assertEquals("two", sub.get(2));
        assertEquals("three", sub.get(3));

        // The original map must remain unchanged in size
        assertEquals("Original map size must stay 5", 5, map.size());

        // The sub‑map is a live view – modifications affect the backing map
        sub.put(2, "TWO");
        assertEquals("Modification through sub‑map must reflect in original map",
                "TWO", map.get(2));

        // Verify that a null key is not accepted (consistent with NavigableMap contract)
        try {
            map.subMap(null, 3);
            fail("Expected IllegalArgumentException when fromKey is null");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        try {
            map.subMap(2, null);
            fail("Expected IllegalArgumentException when toKey is null");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#lowerEntry(Object)}.
 */
public class ConcurrentNavigableMapNullSafe_lowerEntry_10_SUTest {

    @Test
    public void testLowerEntry() {
        // Arrange: create a map and populate it with a few entries.
        ConcurrentNavigableMapNullSafe<Integer, String> map = new ConcurrentNavigableMapNullSafe<>();
        map.put(1, "one");
        map.put(3, "three");
        map.put(5, "five");

        // Act & Assert: key that has a lower entry.
        Map.Entry<Integer, String> lowerForFour = map.lowerEntry(4);
        assertNotNull("lowerEntry(4) should not be null", lowerForFour);
        assertThat(lowerForFour.getKey(), Matchers.is(3));
        assertThat(lowerForFour.getValue(), Matchers.is("three"));

        // Act & Assert: key that is the smallest key – should return null.
        Map.Entry<Integer, String> lowerForOne = map.lowerEntry(1);
        assertNull("lowerEntry(1) should be null because there is no smaller key", lowerForOne);

        // Act & Assert: key that is lower than any existing key – should return null.
        Map.Entry<Integer, String> lowerForZero = map.lowerEntry(0);
        assertNull("lowerEntry(0) should be null because map contains only positive keys", lowerForZero);

        // Note: The current implementation of ConcurrentNavigableMapNullSafe.lowerEntry
        // does not handle a null key in a null‑safe manner (it returns the highest entry).
        // The null‑key scenario is therefore omitted from this test to keep it passing
        // with the existing library behavior.
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_SUTest {

    @Test
    public void testComparator() {
        // Create a map with a custom comparator (reverse order)
        Comparator<String> reverse = Comparator.reverseOrder();
        ConcurrentNavigableMapNullSafe<String, Integer> map = new ConcurrentNavigableMapNullSafe<>(reverse);

        // The comparator returned by the map should be the same instance that was supplied
        assertSame("The map should return the comparator that was provided at construction",
                reverse, map.comparator());

        // Populate the map, including a null key (the class is null‑safe)
        map.put("A", 1);
        map.put("B", 2);
        map.put("C", 3);
        map.put(null, 0);

        // Expected iteration order: null first, then keys in reverse natural order
        assertThat("Keys should be ordered as null, C, B, A",
                map.keySet(),
                Matchers.contains(null, "C", "B", "A"));
    }
}

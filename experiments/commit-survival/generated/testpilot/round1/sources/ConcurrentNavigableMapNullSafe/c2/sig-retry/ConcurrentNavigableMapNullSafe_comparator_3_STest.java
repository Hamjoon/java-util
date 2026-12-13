package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ConcurrentSkipListMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_STest {

    @Test
    public void testComparator() {
        // 1. Underlying map with natural ordering (no explicit comparator)
        ConcurrentSkipListMap<String, Integer> naturalMap = new ConcurrentSkipListMap<>();
        ConcurrentNavigableMapNullSafe<String, Integer> naturalWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(naturalMap);

        // The comparator for a naturally ordered map should be null
        Comparator<? super String> naturalComparator = naturalWrapper.comparator();
        assertNull("Comparator should be null for natural ordering", naturalComparator);

        // 2. Underlying map with an explicit comparator (reverse order)
        Comparator<String> reverseComparator = Collections.reverseOrder();
        ConcurrentSkipListMap<String, Integer> reverseMap = new ConcurrentSkipListMap<>(reverseComparator);
        ConcurrentNavigableMapNullSafe<String, Integer> reverseWrapper =
                new ConcurrentNavigableMapNullSafe<String, Integer>(reverseMap);

        // The wrapper should expose the same comparator instance
        Comparator<? super String> exposedComparator = reverseWrapper.comparator();
        assertThat("Comparator should be the same instance as the underlying map's comparator",
                exposedComparator, Matchers.sameInstance(reverseComparator));

        // Verify that the comparator actually orders keys in reverse order
        assertTrue("Comparator should order \"b\" before \"a\" in reverse order",
                exposedComparator.compare("b", "a") < 0);
        assertTrue("Comparator should order \"a\" after \"b\" in reverse order",
                exposedComparator.compare("a", "b") > 0);
        assertEquals("Comparator should consider equal keys as equal",
                0, exposedComparator.compare("c", "c"));
    }
}

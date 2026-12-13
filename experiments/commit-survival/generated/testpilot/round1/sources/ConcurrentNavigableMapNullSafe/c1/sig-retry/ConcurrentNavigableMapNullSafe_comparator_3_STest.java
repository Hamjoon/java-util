package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableMapNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Comparator;
import java.util.TreeMap;

/**
 * Tests for {@link ConcurrentNavigableMapNullSafe#comparator()}.
 */
public class ConcurrentNavigableMapNullSafe_comparator_3_STest {

    @Test
    public void testComparator() {
        // 1. Map with natural ordering – comparator() should return null
        ConcurrentNavigableMapNullSafe<Integer, String> naturalMap =
                new ConcurrentNavigableMapNullSafe<>(new TreeMap<Integer, String>());
        assertNull("Comparator should be null when the underlying map uses natural ordering",
                naturalMap.comparator());

        // 2. Map with an explicit comparator – comparator() should return that same instance
        Comparator<Integer> reverseOrder = Comparator.reverseOrder();
        TreeMap<Integer, String> reverseTree = new TreeMap<Integer, String>(reverseOrder);
        ConcurrentNavigableMapNullSafe<Integer, String> customMap =
                new ConcurrentNavigableMapNullSafe<>(reverseTree);

        // The comparator returned by the wrapper must be the same instance we supplied
        assertThat("Comparator should be the same instance supplied to the underlying map",
                customMap.comparator(), Matchers.sameInstance(reverseOrder));
    }
}

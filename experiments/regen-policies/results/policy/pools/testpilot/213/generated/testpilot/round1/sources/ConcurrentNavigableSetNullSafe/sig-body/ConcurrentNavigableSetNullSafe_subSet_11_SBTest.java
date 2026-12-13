package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;

public class ConcurrentNavigableSetNullSafe_subSet_11_SBTest {

    @Test
    public void testSubSet() {
        // Prepare an internal NavigableSet with a known ordering
        NavigableSet<Integer> internal = new TreeSet<>();
        internal.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap it with the null‑safe implementation (no custom comparator needed for natural order)
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(internal, null);

        // 1) fromInclusive = true, toInclusive = false  => [2,4)
        NavigableSet<Integer> sub1 = set.subSet(2, true, 4, false);
        assertThat("subSet(2, true, 4, false) should contain 2 and 3", sub1, Matchers.containsInAnyOrder(2, 3));
        assertEquals("Size of subSet(2, true, 4, false) should be 2", 2, sub1.size());
        assertTrue("Returned subSet should also be a ConcurrentNavigableSetNullSafe", sub1 instanceof ConcurrentNavigableSetNullSafe);

        // 2) fromInclusive = false, toInclusive = true => (2,4]
        NavigableSet<Integer> sub2 = set.subSet(2, false, 4, true);
        assertThat("subSet(2, false, 4, true) should contain 3 and 4", sub2, Matchers.containsInAnyOrder(3, 4));
        assertEquals("Size of subSet(2, false, 4, true) should be 2", 2, sub2.size());
        assertTrue("Returned subSet should also be a ConcurrentNavigableSetNullSafe", sub2 instanceof ConcurrentNavigableSetNullSafe);
    }
}

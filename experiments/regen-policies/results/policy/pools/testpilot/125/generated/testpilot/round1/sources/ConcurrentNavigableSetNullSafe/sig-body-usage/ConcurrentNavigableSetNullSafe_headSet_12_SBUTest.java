package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_SBUTest {

    @Test
    public void testHeadSet() {
        // Create a set containing several integers and a null element.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // --------------------------------------------------------------------
        // 1. Exclusive headSet – elements strictly less than 5.
        // --------------------------------------------------------------------
        NavigableSet<Integer> exclusive = set.headSet(5, false);
        // Expected: 1, 3 (null is considered greater than any non‑null value)
        assertThat(exclusive, Matchers.containsInAnyOrder(1, 3));

        // --------------------------------------------------------------------
        // 2. Inclusive headSet – elements less than or equal to 5.
        // --------------------------------------------------------------------
        NavigableSet<Integer> inclusive = set.headSet(5, true);
        // Expected: 1, 3, 5
        assertThat(inclusive, Matchers.containsInAnyOrder(1, 3, 5));

        // --------------------------------------------------------------------
        // 3. headSet up to null (exclusive) – null is treated as the maximum
        //    element, so all non‑null values should be returned.
        // --------------------------------------------------------------------
        NavigableSet<Integer> toNullExclusive = set.headSet(null, false);
        // Expected: 1, 3, 5, 7
        assertThat(toNullExclusive, Matchers.containsInAnyOrder(1, 3, 5, 7));

        // --------------------------------------------------------------------
        // 4. headSet up to null (inclusive) – should also contain the null element.
        // --------------------------------------------------------------------
        NavigableSet<Integer> toNullInclusive = set.headSet(null, true);
        // Expected: 1, 3, 5, 7, null
        assertThat(toNullInclusive, Matchers.containsInAnyOrder(1, 3, 5, 7, null));
    }
}

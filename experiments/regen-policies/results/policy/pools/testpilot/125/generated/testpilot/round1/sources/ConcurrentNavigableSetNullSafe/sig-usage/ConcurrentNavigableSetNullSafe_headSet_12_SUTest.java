package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_SUTest {

    @Test
    public void testHeadSet() {
        // Arrange – create a null‑safe navigable set with a mixture of values
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act & Assert – exclusive upper bound
        SortedSet<Integer> exclusive = set.headSet(5, false);
        assertEquals("Exclusive headSet should contain two elements", 2, exclusive.size());
        assertThat("Elements should be 1 and 3 in order", exclusive, Matchers.contains(1, 3));

        // Act & Assert – inclusive upper bound
        SortedSet<Integer> inclusive = set.headSet(5, true);
        assertEquals("Inclusive headSet should contain three elements", 3, inclusive.size());
        assertThat("Elements should be 1, 3 and 5 in order", inclusive, Matchers.contains(1, 3, 5));

        // Act & Assert – headSet up to null (inclusive) should return the whole set
        SortedSet<Integer> toNullInclusive = set.headSet(null, true);
        assertEquals("headSet(null, true) should contain all elements", set.size(), toNullInclusive.size());
        assertTrue("All original elements must be present", toNullInclusive.containsAll(set));

        // Act & Assert – headSet up to null (exclusive) should contain everything except the null element
        SortedSet<Integer> toNullExclusive = set.headSet(null, false);
        assertEquals("headSet(null, false) should contain all non‑null elements", set.size() - 1, toNullExclusive.size());
        assertFalse("Null must not be present when exclusive", toNullExclusive.contains(null));
        assertTrue("Non‑null elements must be present", toNullExclusive.containsAll(Arrays.asList(1, 3, 5, 7)));
    }
}

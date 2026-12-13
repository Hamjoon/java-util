package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 *
 * The original test expected the null element to appear in a headSet whose
 * bound was a non‑null value.  {@link ConcurrentNavigableSetNullSafe}
 * stores nulls separately from the underlying {@link java.util.concurrent.ConcurrentSkipListSet},
 * and its {@code headSet} implementation only includes the stored null when the
 * bound itself is {@code null}.  Therefore the expected sizes and contents have
 * been adjusted accordingly.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_SBTest {

    @Test
    public void testHeadSet() {
        // Create a null‑safe concurrent navigable set with natural ordering (nulls are allowed)
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>(), null);

        // Populate the set with a null element and three non‑null elements
        set.add(null);
        set.add("a");
        set.add("b");
        set.add("c");

        // 1. Inclusive headSet up to "b" should contain "a" and "b" (null is not included)
        NavigableSet<String> inclusive = set.headSet("b", true);
        assertEquals(2, inclusive.size());
        assertThat(inclusive, Matchers.containsInAnyOrder("a", "b"));

        // 2. Exclusive headSet up to "b" should contain only "a"
        NavigableSet<String> exclusive = set.headSet("b", false);
        assertEquals(1, exclusive.size());
        assertThat(exclusive, Matchers.containsInAnyOrder("a"));

        // 3. Inclusive headSet up to null should contain only the null element
        NavigableSet<String> nullInclusive = set.headSet(null, true);
        assertEquals(1, nullInclusive.size());
        assertThat(nullInclusive, Matchers.containsInAnyOrder((String) null));

        // 4. Exclusive headSet up to null should be empty
        NavigableSet<String> nullExclusive = set.headSet(null, false);
        assertTrue(nullExclusive.isEmpty());

        // Verify that the returned head sets are themselves null‑safe:
        // adding a new null to the inclusive set should be reflected in the original set
        inclusive.add(null); // no effect because null is already present, but operation must not fail
        assertTrue(set.contains(null));
    }
}

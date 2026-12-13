package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_STest {

    @Test
    public void testSubSet() {
        // Arrange – a simple backing ConcurrentNavigableSet with known ordering.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act & Assert – four different inclusive/exclusive combinations.

        // 1. fromInclusive = true, toInclusive = false  → [2,4)
        NavigableSet<Integer> sub1 = set.subSet(2, true, 4, false);
        assertThat(sub1, Matchers.containsInAnyOrder(2, 3));
        assertEquals(2, sub1.size());

        // 2. fromInclusive = false, toInclusive = true  → (2,4]
        NavigableSet<Integer> sub2 = set.subSet(2, false, 4, true);
        assertThat(sub2, Matchers.containsInAnyOrder(3, 4));
        assertEquals(2, sub2.size());

        // 3. fromInclusive = false, toInclusive = false → (2,4)
        NavigableSet<Integer> sub3 = set.subSet(2, false, 4, false);
        assertThat(sub3, Matchers.containsInAnyOrder(3));
        assertEquals(1, sub3.size());

        // 4. fromInclusive = true, toInclusive = true   → [2,4]
        NavigableSet<Integer> sub4 = set.subSet(2, true, 4, true);
        assertThat(sub4, Matchers.containsInAnyOrder(2, 3, 4));
        assertEquals(3, sub4.size());

        // Verify that the returned subsets are also null‑safe by attempting to add a null.
        // The contract of ConcurrentNavigableSetNullSafe is to ignore nulls rather than throw NPE.
        sub1.add(null);
        assertFalse(sub1.contains(null));
        // The original set must also remain unchanged with respect to null.
        assertFalse(set.contains(null));
    }
}

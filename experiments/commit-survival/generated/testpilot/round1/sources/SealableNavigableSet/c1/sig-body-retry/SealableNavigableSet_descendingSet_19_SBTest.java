package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.function.Supplier;

/**
 * Tests for {@link SealableNavigableSet#descendingSet()}.
 */
public class SealableNavigableSet_descendingSet_19_SBTest {

    @Test
    public void testDescendingSet() {
        // ---------- non‑sealed scenario ----------
        Supplier<Boolean> notSealed = () -> false;
        TreeSet<Integer> base = new TreeSet<>(Arrays.asList(1, 2, 3));
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(base, notSealed);

        // descendingSet should present the elements in reverse order
        NavigableSet<Integer> desc = set.descendingSet();
        assertThat(desc, Matchers.contains(3, 2, 1));

        // modifications through the descending view must affect the original set
        assertTrue(desc.add(4));
        assertTrue(set.contains(4));
        assertThat(desc, Matchers.contains(4, 3, 2, 1));

        // ---------- sealed scenario ----------
        Supplier<Boolean> sealed = () -> true;
        TreeSet<Integer> baseSealed = new TreeSet<>(Arrays.asList(5, 6, 7));
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(baseSealed, sealed);

        NavigableSet<Integer> descSealed = sealedSet.descendingSet();
        // order must still be reversed
        assertThat(descSealed, Matchers.contains(7, 6, 5));

        // any mutating operation on a sealed descending set must throw UnsupportedOperationException
        try {
            descSealed.add(8);
            fail("Expected UnsupportedOperationException when adding to a sealed descending set");
        } catch (UnsupportedOperationException expected) {
            // expected exception
        }

        // ensure the underlying set has not been modified
        assertFalse(sealedSet.contains(8));
        assertThat(descSealed, Matchers.contains(7, 6, 5));
    }
}

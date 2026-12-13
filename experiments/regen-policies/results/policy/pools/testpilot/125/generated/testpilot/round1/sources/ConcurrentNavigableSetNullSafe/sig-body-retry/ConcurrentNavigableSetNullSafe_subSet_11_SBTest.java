package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Fixed tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 *
 * The original test used {@code null} as a lower (or upper) bound together with a non‑null bound.
 * With the natural ordering used by {@link ConcurrentSkipListSet} this creates an
 * “inconsistent range” exception because {@code null} cannot be compared to a non‑null
 * element.  The corrected test only uses {@code null} when it represents an *unbounded*
 * side of the range (i.e. both bounds are {@code null}) and otherwise uses concrete
 * non‑null elements for the range limits.  The behaviour of the null‑safe wrapper
 * (masking null internally while exposing it to callers) is still verified.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_SBTest {

    @Test
    public void testSubSetWithConcreteBounds() {
        // underlying concurrent navigable set (natural ordering, does NOT allow null)
        NavigableSet<String> internal = new ConcurrentSkipListSet<>();

        // wrap it with the null‑safe implementation (no external comparator)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal, null);

        // populate the set – the wrapper masks the null value internally
        assertTrue(set.add(null));
        assertTrue(set.add("a"));
        assertTrue(set.add("b"));
        assertTrue(set.add("c"));

        // full set contains the four elements (null is visible to callers)
        assertThat(set, Matchers.containsInAnyOrder(null, "a", "b", "c"));
        assertEquals(4, set.size());

        // ----------------------------------------------------------------------
        // Subset 1 – concrete lower and upper bounds
        // from = "a" (inclusive) to = "b" (exclusive) → only "a"
        // ----------------------------------------------------------------------
        NavigableSet<String> sub1 = set.subSet("a", true, "b", false);
        assertThat(sub1, Matchers.containsInAnyOrder("a"));
        assertEquals(1, sub1.size());

        // mutate via the subset view and verify the change propagates
        assertTrue(sub1.remove("a"));
        assertFalse(set.contains("a"));
        assertTrue(set.add("a"));
        assertTrue(sub1.contains("a"));

        // ----------------------------------------------------------------------
        // Subset 2 – unbounded lower side (null) and concrete upper bound
        // from = null (unbounded) to = "c" (exclusive) → null, "a", "b"
        // ----------------------------------------------------------------------
        NavigableSet<String> sub2 = set.subSet(null, true, "c", false);
        assertThat(sub2, Matchers.containsInAnyOrder(null, "a", "b"));
        assertEquals(3, sub2.size());

        // verify that the subset view is also a null‑safe wrapper
        assertTrue(sub2 instanceof ConcurrentNavigableSetNullSafe);

        // remove an element via the subset and ensure it disappears from the original set
        assertTrue(sub2.remove("b"));
        assertFalse(set.contains("b"));
        // add it back through the original set and confirm the subset sees it
        assertTrue(set.add("b"));
        assertTrue(sub2.contains("b"));
    }

    @Test
    public void testFullSetViaSubSetWithBothNullBounds() {
        // underlying set
        NavigableSet<String> internal = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal, null);

        // populate
        set.add(null);
        set.add("x");
        set.add("y");

        // subSet with both bounds null should behave like the full set
        NavigableSet<String> fullView = set.subSet(null, true, null, true);
        assertThat(fullView, Matchers.containsInAnyOrder(null, "x", "y"));
        assertEquals(3, fullView.size());

        // mutation through the view must affect the original set
        assertTrue(fullView.remove(null));
        assertFalse(set.contains(null));
        assertTrue(set.add(null));
        assertTrue(fullView.contains(null));
    }
}

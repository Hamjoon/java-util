package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
 *
 * The original test used {@code null} as a bound for {@code subSet}.  The
 * {@code ConcurrentNavigableSetNullSafe.subSet(Object, Object)} implementation
 * only accepts {@code null} when **both** bounds are {@code null} (i.e. a view
 * of the whole set).  Supplying a single {@code null} bound results in an
 * {@link IllegalArgumentException} with the message “inconsistent range”.
 *
 * This fixed test reflects that contract:
 * <ul>
 *   <li>When both bounds are {@code null} the whole set is returned.</li>
 *   <li>When only one bound is {@code null} an {@code IllegalArgumentException}
 *       is expected.</li>
 *   <li>The remaining behaviour (ordinary subset, view semantics) is unchanged.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_SBTest {

    @Test
    public void testSubSet() {
        // create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());
        set.add("a");
        set.add("b");
        set.add("c");

        // 1. ordinary subset (inclusive lower, exclusive upper)
        SortedSet<String> sub = set.subSet("a", "c");
        assertEquals("Subset size should be 2 (a,b)", 2, sub.size());
        assertTrue("Subset must contain 'a'", sub.contains("a"));
        assertTrue("Subset must contain 'b'", sub.contains("b"));
        assertFalse("Subset must not contain 'c'", sub.contains("c"));

        // 2. null lower bound – should throw IllegalArgumentException
        try {
            set.subSet(null, "b");
            fail("Expected IllegalArgumentException for null lower bound");
        } catch (IllegalArgumentException e) {
            // expected – message may be "inconsistent range"
        }

        // 3. null upper bound – should throw IllegalArgumentException
        try {
            set.subSet("b", null);
            fail("Expected IllegalArgumentException for null upper bound");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 4. both bounds null – should return a view of the whole set
        SortedSet<String> subNullBoth = set.subSet(null, null);
        assertEquals("Subset with both bounds null should contain all elements", 3, subNullBoth.size());
        assertTrue("Subset with both bounds null must contain all original elements",
                subNullBoth.containsAll(set));

        // 5. view semantics – modifications through the view affect the original set
        // remove an element via the first subset view
        assertTrue("Element 'a' should be present before removal", set.contains("a"));
        sub.remove("a");
        assertFalse("Element 'a' must be removed from the original set", set.contains("a"));
        assertFalse("Element 'a' must be removed from the subset view", sub.contains("a"));

        // remove an element via the whole‑set view (both bounds null)
        assertTrue("Element 'c' should be present before removal", set.contains("c"));
        subNullBoth.remove("c");
        assertFalse("Element 'c' must be removed from the original set", set.contains("c"));
        assertFalse("Element 'c' must be removed from the both‑null view", subNullBoth.contains("c"));
    }
}

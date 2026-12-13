package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)}.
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

        // 2. null lower bound – should behave as the beginning of the set
        SortedSet<String> subNullLow = set.subSet(null, "b");
        assertEquals("Subset with null lower bound should contain only 'a'", 1, subNullLow.size());
        assertTrue("Subset with null lower bound must contain 'a'", subNullLow.contains("a"));
        assertFalse("Subset with null lower bound must not contain 'b'", subNullLow.contains("b"));

        // 3. null upper bound – should behave as the end of the set
        SortedSet<String> subNullHigh = set.subSet("b", null);
        assertEquals("Subset with null upper bound should contain 'b' and 'c'", 2, subNullHigh.size());
        assertTrue("Subset with null upper bound must contain 'b'", subNullHigh.contains("b"));
        assertTrue("Subset with null upper bound must contain 'c'", subNullHigh.contains("c"));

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

        // remove an element via the null‑upper‑bound view
        assertTrue("Element 'c' should be present before removal", set.contains("c"));
        subNullHigh.remove("c");
        assertFalse("Element 'c' must be removed from the original set", set.contains("c"));
        assertFalse("Element 'c' must be removed from the null‑upper‑bound view", subNullHigh.contains("c"));
    }
}

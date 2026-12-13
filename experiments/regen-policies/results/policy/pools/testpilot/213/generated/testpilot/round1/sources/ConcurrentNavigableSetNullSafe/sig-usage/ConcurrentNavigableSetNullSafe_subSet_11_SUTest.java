package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_SUTest {

    @Test
    public void testSubSet() {
        // Arrange – create a null‑safe navigable set and populate it.
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act – obtain a subset that is inclusive of the lower bound and exclusive of the upper bound.
        NavigableSet<Integer> subset = set.subSet(3, true, 7, false);

        // Assert – the subset should contain exactly 3 and 5, in natural order.
        assertEquals("Subset size should be 2", 2, subset.size());
        assertThat("Subset contents", subset, Matchers.contains(3, 5));

        // Act – obtain a subset that is exclusive on both ends.
        NavigableSet<Integer> exclusiveSubset = set.subSet(2, false, 7, false);
        // Assert – should contain the same elements as the previous subset (3 and 5).
        assertEquals("Exclusive subset size should be 2", 2, exclusiveSubset.size());
        assertThat("Exclusive subset contents", exclusiveSubset, Matchers.contains(3, 5));

        // Act – obtain a subset that is inclusive on both ends.
        NavigableSet<Integer> inclusiveSubset = set.subSet(3, true, 7, true);
        // Assert – should contain 3, 5 and 7.
        assertEquals("Inclusive subset size should be 3", 3, inclusiveSubset.size());
        assertThat("Inclusive subset contents", inclusiveSubset, Matchers.contains(3, 5, 7));

        // Verify that modifications to the subset are reflected in the original set.
        inclusiveSubset.remove(5);
        assertFalse("Original set should no longer contain 5 after removal from subset", set.contains(5));
        assertEquals("Original set size should be reduced by one", 4, set.size());

        // Verify that the subset view updates accordingly.
        assertFalse("Subset should no longer contain 5 after removal", inclusiveSubset.contains(5));
        assertEquals("Subset size should now be 2", 2, inclusiveSubset.size());
    }
}

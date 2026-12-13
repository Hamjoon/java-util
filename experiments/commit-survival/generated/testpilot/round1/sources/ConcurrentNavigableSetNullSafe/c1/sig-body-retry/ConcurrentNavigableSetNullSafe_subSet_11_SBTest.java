package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Comparator;

public class ConcurrentNavigableSetNullSafe_subSet_11_SBTest {

    @Test
    public void testSubSet() {
        // Use a comparator that can handle null values.
        Comparator<String> nullSafeComparator = Comparator.nullsFirst(Comparator.naturalOrder());

        // Create a real concurrent navigable set (does NOT allow nulls) and wrap it.
        NavigableSet<String> internal = new ConcurrentSkipListSet<>(nullSafeComparator);
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(internal, nullSafeComparator);

        // Populate the set with null and several non‑null values.
        set.add(null);
        set.add("a");
        set.add("b");
        set.add("c");
        set.add("d");

        // Obtain a subset from null (inclusive) to "c" (exclusive).
        NavigableSet<String> sub = set.subSet(null, true, "c", false);

        // The subset should be a ConcurrentNavigableSetNullSafe instance.
        assertTrue("subSet should be a ConcurrentNavigableSetNullSafe", sub instanceof ConcurrentNavigableSetNullSafe);

        // Expected elements are null, "a", and "b".
        assertThat("subset size", sub, hasSize(3));
        assertThat("subset contents", sub, containsInAnyOrder(null, "a", "b"));

        // Mutating the subset must affect the original set.
        sub.add("b2");
        assertTrue("original set should contain element added via subset", set.contains("b2"));
        assertTrue("subset should contain the newly added element", sub.contains("b2"));
        assertEquals("original set size should be original size + 1", 6, set.size());

        // Removing an element via the subset must also remove it from the original set.
        assertTrue("remove via subset returns true", sub.remove("a"));
        assertFalse("original set should no longer contain removed element", set.contains("a"));
        assertFalse("subset should no longer contain removed element", sub.contains("a"));
        assertEquals("original set size after removal", 5, set.size());
    }
}

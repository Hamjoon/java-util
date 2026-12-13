package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Comparator;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingSet()}.
 */
public class ConcurrentNavigableSetNullSafe_descendingSet_9_SBTest {

    @Test
    public void testDescendingSet() {
        // Create a backing concurrent navigable set and wrap it with the null‑safe wrapper.
        ConcurrentSkipListSet<Integer> backingSet = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> safeSet =
                new ConcurrentNavigableSetNullSafe<>(backingSet, (Comparator<Integer>) null);

        // Populate the set.
        safeSet.add(1);
        safeSet.add(2);
        safeSet.add(3);

        // Obtain the descending view.
        NavigableSet<Integer> descending = safeSet.descendingSet();

        // The descending view must also be a ConcurrentNavigableSetNullSafe instance.
        assertTrue("descendingSet should be a ConcurrentNavigableSetNullSafe",
                descending instanceof ConcurrentNavigableSetNullSafe);

        // Verify the order is the reverse of insertion order.
        assertThat("Elements should be in descending order",
                descending, contains(3, 2, 1));

        // Adding an element through the descending view must affect the original set.
        descending.add(4);
        assertTrue("Original set should contain element added via descending view", safeSet.contains(4));
        assertThat("Descending view should reflect the newly added element at the correct position",
                descending, contains(4, 3, 2, 1));

        // Null values must be ignored (null‑safe behavior) – no exception and no insertion.
        descending.add(null);
        assertFalse("Null should not be added to the set", safeSet.contains(null));
        assertFalse("Descending view should not contain null", descending.contains(null));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_STest {

    @Test
    public void testSubSet() {
        // Create a null‑safe concurrent navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with a known ordered collection
        set.addAll(Arrays.asList(1, 2, 3, 4, 5, 6));

        // 1️⃣  Normal sub‑set with explicit inclusivity/exclusivity flags
        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);
        List<Integer> expectedSub = Arrays.asList(2, 3, 4);
        assertEquals("subSet(2, true, 5, false) should contain 2,3,4", expectedSub, new ArrayList<>(sub));

        // Verify that the view is live – removing through the view affects the backing set
        assertTrue("Element 3 must be present before removal", set.contains(3));
        sub.remove(3);
        assertFalse("Element 3 must be removed from the backing set via the view", set.contains(3));
        assertFalse("Element 3 must no longer appear in the sub‑set view", sub.contains(3));

        // 2️⃣  Sub‑set where the lower bound is null (null‑safe handling)
        //    The implementation treats a null lower bound as the absolute start of the set.
        NavigableSet<Integer> subNullLow = set.subSet(null, true, 3, true);
        List<Integer> expectedNullLow = Arrays.asList(1, 2, 3);
        assertEquals("subSet(null, true, 3, true) should contain 1,2,3", expectedNullLow, new ArrayList<>(subNullLow));

        // Adding an element that is lower than any existing element should be visible in the null‑low view
        set.add(0);
        assertTrue("Backing set must contain the newly added element 0", set.contains(0));
        assertTrue("Null‑low sub‑set view must reflect the newly added element 0", subNullLow.contains(0));

        // 3️⃣  Sub‑set where the upper bound is null (null‑safe handling)
        //    The implementation treats a null upper bound as the absolute end of the set.
        NavigableSet<Integer> subNullHigh = set.subSet(4, true, null, true);
        List<Integer> expectedNullHigh = Arrays.asList(4, 5, 6, 0);
        // The order of a NavigableSet is natural; after adding 0 it becomes the first element,
        // but the sub‑set starting at 4 will not include 0. Hence we sort the expected list.
        expectedNullHigh = new ArrayList<>(Arrays.asList(4, 5, 6));
        assertEquals("subSet(4, true, null, true) should contain 4,5,6", expectedNullHigh, new ArrayList<>(subNullHigh));
    }
}

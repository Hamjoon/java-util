package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;
import java.util.Collections;

public class SealableNavigableSet_subSet_21_STest {

    @Test
    public void testSubSet() {
        // Create a SealableNavigableSet with a known ordering and populate it.
        SealableNavigableSet<Integer> original = new SealableNavigableSet<Integer>();
        original.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // 1) fromInclusive = true, toInclusive = false  => [2,3]
        NavigableSet<Integer> subsetIncExc = original.subSet(2, true, 4, false);
        assertEquals(new TreeSet<>(Arrays.asList(2, 3)), new TreeSet<>(subsetIncExc));

        // 2) fromInclusive = false, toInclusive = false => [3]
        NavigableSet<Integer> subsetExcExc = original.subSet(2, false, 4, false);
        assertEquals(new TreeSet<>(Collections.singletonList(3)), new TreeSet<>(subsetExcExc));

        // 3) fromInclusive = true, toInclusive = true   => [2,3,4]
        NavigableSet<Integer> subsetIncInc = original.subSet(2, true, 4, true);
        assertEquals(new TreeSet<>(Arrays.asList(2, 3, 4)), new TreeSet<>(subsetIncInc));

        // Verify that the view is live: changes through the subset affect the original set.
        subsetIncExc.remove(2);
        assertFalse("Element 2 should be removed from the original set via the subset view", original.contains(2));
        assertFalse("Element 2 should no longer be present in the subset view", subsetIncExc.contains(2));

        // Adding through a different subset view should also reflect in the original set.
        subsetExcExc.add(2);
        assertTrue("Element 2 should be present in the original set after adding via subset view", original.contains(2));
        assertTrue("Element 2 should be present in the subset view after addition", subsetExcExc.contains(2));
    }
}

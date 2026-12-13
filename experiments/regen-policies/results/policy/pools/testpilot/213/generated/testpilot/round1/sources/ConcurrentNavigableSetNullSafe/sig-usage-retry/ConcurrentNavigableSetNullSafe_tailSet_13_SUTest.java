package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_tailSet_13_SUTest {

    @Test
    public void testTailSet() {
        // Arrange: create a null‑safe navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act & Assert: inclusive tailSet should contain the fromElement and everything after it
        NavigableSet<Integer> inclusive = set.tailSet(5, true);
        assertEquals(Arrays.asList(5, 7, null), new ArrayList<>(inclusive));

        // Act & Assert: exclusive tailSet should omit the fromElement
        NavigableSet<Integer> exclusive = set.tailSet(5, false);
        assertEquals(Arrays.asList(7, null), new ArrayList<>(exclusive));

        // Mutability check: changes to the view do NOT affect the original set
        // (ConcurrentNavigableSetNullSafe returns a copy for tailSet, so removal is local)
        boolean removed = exclusive.remove(7);
        assertTrue("Element 7 should be removable from the view", removed);
        assertFalse("View should no longer contain 7", exclusive.contains(7));
        assertTrue("Original set should still contain 7", set.contains(7));

        // Edge case: fromElement that is lower than any element in the set
        NavigableSet<Integer> fromZero = set.tailSet(0, true);
        // Since the original set still contains 7, it must appear in the result
        assertEquals(Arrays.asList(1, 3, 5, 7, null), new ArrayList<>(fromZero));

        // Edge case: fromElement that is null (should return a set containing only null)
        NavigableSet<Integer> fromNull = set.tailSet(null, true);
        assertEquals(Collections.singletonList(null), new ArrayList<>(fromNull));
    }
}

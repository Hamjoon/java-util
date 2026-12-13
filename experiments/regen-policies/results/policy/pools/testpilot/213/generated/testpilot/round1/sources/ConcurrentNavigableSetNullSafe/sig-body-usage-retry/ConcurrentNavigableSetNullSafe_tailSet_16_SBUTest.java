package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_tailSet_16_SBUTest {

    @Test
    public void testTailSet() {
        // Create a set that contains null and several integers
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // 1) Verify tailSet(fromElement) returns the correct view (including null)
        SortedSet<Integer> tail = set.tailSet(5);
        List<Integer> expectedTail = Arrays.asList(5, 7, null);
        assertEquals("tailSet(5) should contain 5, 7 and null in order",
                     expectedTail, new ArrayList<>(tail));

        // 2) Verify tailSet(null) returns only the null element.
        //    In ConcurrentNavigableSetNullSafe null is treated as the highest element,
        //    so the tail set starting at null contains just null.
        SortedSet<Integer> tailAll = set.tailSet(null);
        List<Integer> expectedAll = Collections.singletonList(null);
        assertEquals("tailSet(null) should contain only null",
                     expectedAll, new ArrayList<>(tailAll));

        // 3) Mutations on the returned view must affect the original set
        //    Remove an element via the tail view
        assertTrue("Tail view should contain 5 before removal", tail.contains(5));
        tail.remove(5);
        assertFalse("Original set should no longer contain 5 after removal via tail view",
                    set.contains(5));

        //    Add a new element via the tail view
        tail.add(9);
        assertTrue("Original set should contain 9 after addition via tail view",
                   set.contains(9));

        //    Ensure null is still present and correctly ordered
        assertTrue("Original set should still contain null", set.contains(null));
        List<Integer> expectedAfterMod = Arrays.asList(1, 3, 7, 9, null);
        assertEquals("Set ordering after modifications should be as expected",
                     expectedAfterMod, new ArrayList<>(set));
    }
}

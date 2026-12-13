package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.SortedSet;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object)}.
 */
public class SealableNavigableSet_headSet_22_STest {

    @Test
    public void testHeadSet() {
        // Create a SealableNavigableSet and populate it with a known ordering.
        // Use the raw constructor to avoid type‑inference issues with the library's class.
        SealableNavigableSet<Integer> set = new SealableNavigableSet();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // headSet(4) should contain all elements strictly less than 4.
        SortedSet<Integer> head = set.headSet(4);
        assertEquals("headSet should contain three elements", 3, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 2", head.contains(2));
        assertTrue("headSet should contain 3", head.contains(3));
        assertFalse("headSet should not contain the toElement itself (4)", head.contains(4));

        // The view is live: adding an element to the original set that is < 4 appears in the headSet.
        set.add(0);
        assertTrue("headSet should reflect additions to the backing set", head.contains(0));

        // The view is also live in the opposite direction: removing via the headSet removes from the original set.
        head.remove(2);
        assertFalse("Removing via headSet should affect the original set", set.contains(2));

        // Edge case: toElement smaller than any element yields an empty set.
        SortedSet<Integer> emptyHead = set.headSet(0);
        assertTrue("headSet with toElement less than the smallest element should be empty", emptyHead.isEmpty());

        // Edge case: toElement greater than all elements yields a set equal to the original (minus any elements >= toElement).
        SortedSet<Integer> fullHead = set.headSet(10);
        assertEquals("headSet with toElement greater than all elements should contain all current elements",
                set.size(), fullHead.size());
        assertTrue("fullHead should contain all elements of the original set", fullHead.containsAll(set));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_headSet_15_STest {

    @Test
    public void testHeadSet() {
        // ----- setup a base concurrent navigable set -----
        ConcurrentSkipListSet<Integer> base = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(base);

        // ----- normal (non‑null) headSet behavior -----
        SortedSet<Integer> head = safeSet.headSet(3); // should contain 1 and 2 (exclusive)
        assertEquals("headSet should contain exactly two elements", 2, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 2", head.contains(2));
        assertFalse("headSet should not contain the toElement (3)", head.contains(3));

        // modifications to the underlying set must be reflected in the view
        safeSet.add(0);
        assertTrue("underlying set should now contain the newly added element 0", safeSet.contains(0));
        assertTrue("headSet view should reflect the newly added element 0", head.contains(0));

        // ----- null argument handling -----
        SortedSet<Integer> nullHead = safeSet.headSet(null);
        assertNotNull("headSet(null) should never return null", nullHead);
        assertTrue("headSet(null) should be empty (null‑safe behavior)", nullHead.isEmpty());

        // Ensure that calling headSet(null) does not corrupt the original set
        assertEquals("original set size should remain unchanged after null headSet call",
                6, safeSet.size()); // 5 original + the element 0 added earlier
    }
}

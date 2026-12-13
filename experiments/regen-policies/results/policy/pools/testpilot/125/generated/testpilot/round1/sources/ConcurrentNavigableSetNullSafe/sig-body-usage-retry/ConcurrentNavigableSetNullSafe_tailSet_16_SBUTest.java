package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Iterator;
import java.util.SortedSet;

public class ConcurrentNavigableSetNullSafe_tailSet_16_SBUTest {

    @Test
    public void testTailSet() {
        // Create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // 1. Basic tailSet from an existing element (inclusive)
        SortedSet<Integer> tailFrom5 = set.tailSet(5);
        assertEquals("tailSet(5) should contain three elements", 3, tailFrom5.size());
        assertTrue("tailSet(5) should contain 5", tailFrom5.contains(5));
        assertTrue("tailSet(5) should contain 7", tailFrom5.contains(7));
        assertTrue("tailSet(5) should contain null", tailFrom5.contains(null));

        // Verify ordering – null is treated as the greatest element
        Iterator<Integer> it = tailFrom5.iterator();
        assertEquals(Integer.valueOf(5), it.next());
        assertEquals(Integer.valueOf(7), it.next());
        assertNull(it.next());

        // 2. Mutability of the view – changes may NOT reflect in the original set
        // (ConcurrentNavigableSetNullSafe returns a copy for tailSet, so removal only affects the view)
        tailFrom5.remove(7);
        assertTrue("Removing 7 from the tail view should NOT remove it from the original set", set.contains(7));
        assertEquals("Tail view size should shrink after removal", 2, tailFrom5.size());
        assertTrue("Tail view should now contain only 5 and null", tailFrom5.containsAll(Arrays.asList(5, null)));

        // 3. tailSet with a non‑present element (4) – should start at the next higher element
        SortedSet<Integer> tailFrom4 = set.tailSet(4);
        assertEquals("tailSet(4) should contain three elements (5,7,null)", 3, tailFrom4.size());
        assertTrue(tailFrom4.containsAll(Arrays.asList(5, 7, null)));

        // 4. tailSet with null as the fromElement – null is the greatest, so only null is returned
        SortedSet<Integer> tailFromNull = set.tailSet(null);
        assertEquals("tailSet(null) should contain only the null element", 1, tailFromNull.size());
        assertTrue("tailSet(null) should contain null", tailFromNull.contains(null));
    }
}

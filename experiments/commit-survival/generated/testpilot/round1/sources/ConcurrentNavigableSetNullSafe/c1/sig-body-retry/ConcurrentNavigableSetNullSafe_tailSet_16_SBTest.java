package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;

public class ConcurrentNavigableSetNullSafe_tailSet_16_SBTest {

    @Test
    public void testTailSet() {
        // Prepare a backing concurrent navigable set with known ordering
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Verify normal tailSet behaviour (inclusive)
        SortedSet<Integer> tail = safeSet.tailSet(3);
        assertEquals("Tail set should contain three elements (3,4,5)", 3, tail.size());
        assertTrue("Tail set should contain 3", tail.contains(3));
        assertTrue("Tail set should contain 4", tail.contains(4));
        assertTrue("Tail set should contain 5", tail.contains(5));
        assertFalse("Tail set should not contain 2", tail.contains(2));

        // 2. Verify that a *new* tailSet view reflects changes to the backing set.
        // The view returned by tailSet() is not required to be a live view in the
        // ConcurrentNavigableSetNullSafe implementation, so we obtain a fresh view.
        backing.add(6);
        SortedSet<Integer> refreshedTail = safeSet.tailSet(3);
        assertTrue("Refreshed tail set view should reflect newly added element 6", refreshedTail.contains(6));
        assertEquals("Refreshed tail set size should now be 4 after adding 6", 4, refreshedTail.size());

        // 3. Verify that passing a null argument results in NPE (consistent with NavigableSet contract)
        try {
            safeSet.tailSet(null);
            fail("Calling tailSet(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

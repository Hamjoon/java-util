package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Setup a ConcurrentSet with three distinct elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());

        // Retain only elements that are also in the supplied collection
        Collection<Integer> retain = Arrays.asList(2, 3, 4);
        boolean changed = set.retainAll(retain);

        // The method should report a change (element 1 removed)
        assertTrue("retainAll should return true when the set is modified", changed);
        // The set should now contain exactly 2 and 3
        assertEquals(2, set.size());
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));
        assertFalse(set.contains(1));

        // Calling retainAll with a collection that already matches the set should return false
        changed = set.retainAll(Arrays.asList(2, 3));
        assertFalse("retainAll should return false when the set is not modified", changed);
        assertEquals(2, set.size());

        // Retaining with an empty collection should clear the set and return true
        changed = set.retainAll(Collections.emptyList());
        assertTrue("retainAll should return true when clearing a non‑empty set", changed);
        assertTrue("Set should be empty after retaining an empty collection", set.isEmpty());

        // Retaining on an already empty set should return false
        changed = set.retainAll(Collections.emptyList());
        assertFalse("retainAll should return false when the set is already empty", changed);
    }
}

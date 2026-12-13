package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Setup a ConcurrentSet with known elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.addAll(Arrays.asList(1, 2, 3, 4));

        // 1) Remove a collection that partially overlaps the set
        Collection<Integer> toRemove = Arrays.asList(2, 3, 5); // 5 is not present
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should return true when elements are removed", changed);
        assertFalse("Element 2 should have been removed", set.contains(2));
        assertFalse("Element 3 should have been removed", set.contains(3));
        assertTrue("Element 1 should remain", set.contains(1));
        assertTrue("Element 4 should remain", set.contains(4));
        assertFalse("Element 5 was never in the set", set.contains(5));

        // 2) Attempt to remove a collection that has no intersection
        Collection<Integer> noMatch = Collections.singleton(99);
        boolean unchanged = set.removeAll(noMatch);
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("Set size should remain unchanged", 2, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 4)));

        // 3) Verify that passing null throws NullPointerException
        try {
            set.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_addAll_9_STest {

    @Test
    public void testAddAll() {
        // Prepare a CompactSet with some initial elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);

        // Collection to add contains a duplicate (2) and new elements (3,4)
        List<Integer> toAdd = Arrays.asList(2, 3, 4);
        boolean changed = set.addAll(toAdd);

        // addAll should report that the set was modified
        assertTrue("addAll should return true when new elements are added", changed);
        // The set should now contain all unique elements
        assertEquals("Set size should be 4 after adding 3 new unique elements", 4, set.size());
        assertTrue("Set should contain element 1", set.contains(1));
        assertTrue("Set should contain element 2", set.contains(2));
        assertTrue("Set should contain element 3", set.contains(3));
        assertTrue("Set should contain element 4", set.contains(4));

        // Adding an empty collection must not modify the set and must return false
        boolean unchanged = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("Set size must remain unchanged after adding empty collection", 4, set.size());

        // Adding a collection that only contains elements already present must return false
        List<Integer> duplicatesOnly = Arrays.asList(1, 2, 3, 4);
        boolean noChange = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when only duplicates are added", noChange);
        assertEquals("Set size must remain unchanged when only duplicates are added", 4, set.size());

        // Adding a null collection should throw NullPointerException (as per Collection contract)
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

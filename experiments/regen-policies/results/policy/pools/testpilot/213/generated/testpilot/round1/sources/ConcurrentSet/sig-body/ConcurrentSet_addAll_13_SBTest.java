package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // ----------- Scenario 1: collection contains new and duplicate elements -----------
        ConcurrentSet<String> set = new ConcurrentSet<>();
        // pre‑populate the set with a single element
        set.add("a");

        // collection to add: two new elements ("b","c") and one duplicate ("a")
        List<String> toAdd = Arrays.asList("b", "c", "a");
        boolean changed = set.addAll(toAdd);

        // addAll must report that the set was modified
        assertTrue("addAll should return true when at least one new element is added", changed);
        // the set should now contain exactly three distinct elements
        assertEquals("Set should contain three distinct elements after addAll", 3, set.size());
        assertTrue("Set must contain all expected elements", set.containsAll(Arrays.asList("a", "b", "c")));

        // ----------- Scenario 2: collection contains only duplicates -----------
        ConcurrentSet<String> dupSet = new ConcurrentSet<>();
        // initialise with two elements
        dupSet.addAll(Arrays.asList("x", "y"));

        // attempt to add a collection that only repeats those elements
        List<String> dupList = Arrays.asList("x", "y");
        boolean unchanged = dupSet.addAll(dupList);

        // addAll must report that the set was not modified
        assertFalse("addAll should return false when no new elements are added", unchanged);
        // size must stay the same
        assertEquals("Set size must remain unchanged when only duplicates are added", 2, dupSet.size());
        assertTrue("Set must still contain the original elements", dupSet.containsAll(Arrays.asList("x", "y")));
    }
}

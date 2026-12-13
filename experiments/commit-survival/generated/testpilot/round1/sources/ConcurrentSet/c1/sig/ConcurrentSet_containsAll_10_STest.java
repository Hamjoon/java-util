package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentSet_containsAll_10_STest {

    @Test
    public void testContainsAll() {
        // Create a ConcurrentSet and populate it
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add("c");

        // 1. A collection that is a subset of the set – should return true
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // 2. A collection that contains an element not present in the set – should return false
        List<String> notSubset = Arrays.asList("a", "d");
        assertFalse("Set should not contain all elements when one is missing", set.containsAll(notSubset));

        // 3. An empty collection – per Collection contract, should return true
        List<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // 4. A collection that includes null while the set does not contain null – should return false
        List<String> withNull = Arrays.asList("a", null);
        assertFalse("Set should not contain null when it hasn't been added", set.containsAll(withNull));

        // 5. Add null to the set and verify that containsAll now returns true for the same collection
        set.add(null);
        assertTrue("Set should contain null after it has been added", set.containsAll(withNull));
    }
}

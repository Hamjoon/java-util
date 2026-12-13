package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_containsAll_7_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentList with some elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Subset collection – should return true
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("List should contain all elements of subset", list.containsAll(subset));

        // 2. Collection with a missing element – should return false
        List<String> notSubset = Arrays.asList("a", "d");
        assertFalse("List should not contain all elements when one is missing", list.containsAll(notSubset));

        // 3. Empty collection – per contract, should return true
        Collection<String> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. Collection containing null when list does not contain null – should return false
        List<String> withNull = Arrays.asList("a", null);
        assertFalse("List should not contain null unless it is present", list.containsAll(withNull));

        // 5. Add null to the list and verify containsAll now returns true
        list.add(null);
        assertTrue("List should contain null after it has been added", list.containsAll(withNull));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Positive case: element that is present
        assertTrue("List should contain 2", list.contains(2));

        // Negative case: element that is not present
        assertFalse("List should not contain 4", list.contains(4));

        // Null handling: add a null element and verify contains(null) works
        list.add(null);
        assertTrue("List should contain null after it is added", list.contains(null));

        // Ensure that after removing the null, contains(null) returns false
        list.remove(null);
        assertFalse("List should not contain null after removal", list.contains(null));
    }
}

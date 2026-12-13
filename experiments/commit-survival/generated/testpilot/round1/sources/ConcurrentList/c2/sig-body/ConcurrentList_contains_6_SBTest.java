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

        // Positive case: element that was added should be reported as contained
        assertTrue("List should contain 2", list.contains(2));

        // Negative case: element that was not added should not be reported as contained
        assertFalse("List should not contain 4", list.contains(4));

        // Null handling: add a null element and verify contains(null) works
        list.add(null);
        assertTrue("List should contain null after it was added", list.contains(null));

        // After removing an element, contains should reflect the change
        list.remove(Integer.valueOf(2));
        assertFalse("List should not contain 2 after removal", list.contains(2));
    }
}

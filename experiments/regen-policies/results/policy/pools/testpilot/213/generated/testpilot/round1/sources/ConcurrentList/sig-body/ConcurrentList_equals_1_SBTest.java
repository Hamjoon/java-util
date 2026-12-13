package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Create two ConcurrentList instances with identical contents
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.add("alpha");
        list1.add("beta");
        ConcurrentList<String> list2 = new ConcurrentList<>();
        list2.add("alpha");
        list2.add("beta");

        // Reflexive: an object must equal itself
        assertTrue("list should be equal to itself", list1.equals(list1));

        // Symmetric & content equality: two lists with the same elements must be equal
        assertTrue("lists with identical contents should be equal", list1.equals(list2));
        assertTrue("symmetry of equals", list2.equals(list1));

        // Different content: lists with different elements must not be equal
        ConcurrentList<String> list3 = new ConcurrentList<>();
        list3.add("alpha");
        list3.add("gamma");
        assertFalse("lists with different contents should not be equal", list1.equals(list3));

        // Null comparison: must return false
        assertFalse("list should not be equal to null", list1.equals(null));

        // Different type comparison: must return false
        assertFalse("list should not be equal to an object of another type", list1.equals("some string"));
    }
}

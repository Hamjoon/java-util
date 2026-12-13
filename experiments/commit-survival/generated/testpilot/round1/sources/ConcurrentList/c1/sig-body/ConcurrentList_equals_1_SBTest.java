package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ConcurrentList_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Create two ConcurrentList instances with identical contents
        ConcurrentList<Integer> list1 = new ConcurrentList<>();
        list1.add(1);
        list1.add(2);
        list1.add(3);

        ConcurrentList<Integer> list2 = new ConcurrentList<>();
        list2.add(1);
        list2.add(2);
        list2.add(3);

        // Equality with another ConcurrentList having the same elements
        assertTrue("ConcurrentList should be equal to another ConcurrentList with same elements", list1.equals(list2));

        // Equality with a regular List having the same elements
        List<Integer> regularList = Arrays.asList(1, 2, 3);
        assertTrue("ConcurrentList should be equal to a regular List with same elements", list1.equals(regularList));

        // Inequality with a List having different elements
        List<Integer> differentList = Arrays.asList(1, 2);
        assertFalse("ConcurrentList should not be equal to a List with different elements", list1.equals(differentList));

        // Inequality with null
        assertFalse("ConcurrentList should not be equal to null", list1.equals(null));

        // Inequality with an object of a different type
        String notAList = "not a list";
        assertFalse("ConcurrentList should not be equal to an object of a different type", list1.equals(notAList));
    }
}

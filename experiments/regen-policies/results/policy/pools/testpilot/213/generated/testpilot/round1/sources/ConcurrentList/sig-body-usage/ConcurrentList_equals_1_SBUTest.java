package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

public class ConcurrentList_equals_1_SBUTest {

    @Test
    public void testEquals() {
        // Create a ConcurrentList with some elements
        ConcurrentList<String> list1 = new ConcurrentList<>();
        list1.add("a");
        list1.add("b");
        list1.add("c");

        // 1. Equality with a regular List having the same elements
        List<String> arrayList = Arrays.asList("a", "b", "c");
        assertTrue("ConcurrentList should be equal to a List with the same elements", list1.equals(arrayList));

        // 2. Equality with another ConcurrentList having the same elements
        ConcurrentList<String> list2 = new ConcurrentList<>();
        list2.addAll(Arrays.asList("a", "b", "c"));
        assertTrue("Two ConcurrentLists with identical contents should be equal", list1.equals(list2));

        // 3. Inequality when order differs
        ConcurrentList<String> list3 = new ConcurrentList<>();
        list3.addAll(Arrays.asList("c", "b", "a"));
        assertFalse("ConcurrentLists with same elements in different order should not be equal", list1.equals(list3));

        // 4. Inequality with null
        assertFalse("ConcurrentList should not be equal to null", list1.equals(null));

        // 5. Inequality with an object of a different type
        assertFalse("ConcurrentList should not be equal to an object of a different type", list1.equals("not a list"));
    }
}

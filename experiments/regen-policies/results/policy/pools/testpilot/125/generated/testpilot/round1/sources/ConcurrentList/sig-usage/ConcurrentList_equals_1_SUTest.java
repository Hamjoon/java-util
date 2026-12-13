package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConcurrentList_equals_1_SUTest {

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
        assertTrue("Lists with same elements should be equal", list1.equals(list2));
        assertTrue("Symmetric equality should hold", list2.equals(list1));

        // Equality with itself
        assertTrue("List should be equal to itself", list1.equals(list1));

        // Equality with a standard java.util.List having the same elements
        List<Integer> arrayList = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertTrue("ConcurrentList should equal a regular List with same elements", list1.equals(arrayList));
        assertTrue("Regular List should equal ConcurrentList with same elements", arrayList.equals(list1));

        // Different order – should not be equal
        ConcurrentList<Integer> listDifferentOrder = new ConcurrentList<>();
        listDifferentOrder.add(3);
        listDifferentOrder.add(2);
        listDifferentOrder.add(1);
        assertFalse("Lists with same elements in different order should not be equal", list1.equals(listDifferentOrder));

        // Different size – should not be equal
        ConcurrentList<Integer> listShorter = new ConcurrentList<>();
        listShorter.add(1);
        listShorter.add(2);
        assertFalse("Lists of different sizes should not be equal", list1.equals(listShorter));

        // Null comparison – should return false
        assertFalse("List should not be equal to null", list1.equals(null));

        // Comparison with an unrelated type – should return false
        assertFalse("List should not be equal to an object of a different class", list1.equals("not a list"));
    }
}

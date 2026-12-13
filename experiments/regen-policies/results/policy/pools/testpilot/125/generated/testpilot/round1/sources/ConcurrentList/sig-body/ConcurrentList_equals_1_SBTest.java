package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Create two ConcurrentList instances with the same elements
        ConcurrentList<Integer> list1 = new ConcurrentList<>();
        list1.add(1);
        list1.add(2);
        ConcurrentList<Integer> list2 = new ConcurrentList<>();
        list2.add(1);
        list2.add(2);

        // Create a regular List with the same elements and order
        List<Integer> arrayListSame = new ArrayList<>(Arrays.asList(1, 2));

        // Create a regular List with same elements but different order
        List<Integer> arrayListDiffOrder = new ArrayList<>(Arrays.asList(2, 1));

        // Non‑list object
        Object notAList = "I am not a list";

        // Reflexive
        assertTrue("ConcurrentList should be equal to itself", list1.equals(list1));

        // Symmetric with another ConcurrentList having same contents
        assertTrue("Two ConcurrentLists with same elements should be equal", list1.equals(list2));
        assertTrue("Equality should be symmetric", list2.equals(list1));

        // Equality with a standard List having the same elements in the same order
        assertTrue("ConcurrentList should equal a standard List with same elements and order", list1.equals(arrayListSame));
        assertTrue("Standard List should equal ConcurrentList with same elements and order", arrayListSame.equals(list1));

        // Different order -> not equal
        assertFalse("ConcurrentList should not equal a List with same elements in different order", list1.equals(arrayListDiffOrder));

        // Different type -> not equal
        assertFalse("ConcurrentList should not equal an object of a different type", list1.equals(notAList));

        // Null comparison -> not equal
        assertFalse("ConcurrentList should not equal null", list1.equals(null));
    }
}

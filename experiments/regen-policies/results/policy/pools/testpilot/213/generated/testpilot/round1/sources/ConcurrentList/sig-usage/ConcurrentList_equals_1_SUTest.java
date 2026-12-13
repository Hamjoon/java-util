package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConcurrentList_equals_1_SUTest {

    @Test
    public void testEquals() {
        // Create two ConcurrentList instances with identical contents
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        ConcurrentList<Integer> listB = new ConcurrentList<>();

        listA.add(1);
        listA.add(2);
        listA.add(3);

        listB.add(1);
        listB.add(2);
        listB.add(3);

        // Reflexive
        assertTrue("A list should be equal to itself", listA.equals(listA));

        // Symmetric with another ConcurrentList having same elements
        assertTrue("Two ConcurrentLists with same elements should be equal (A.equals(B))", listA.equals(listB));
        assertTrue("Two ConcurrentLists with same elements should be equal (B.equals(A))", listB.equals(listA));

        // Equality with a standard java.util.List having the same elements
        List<Integer> arrayList = new ArrayList<>();
        arrayList.add(1);
        arrayList.add(2);
        arrayList.add(3);
        assertTrue("ConcurrentList should be equal to a regular List with same elements", listA.equals(arrayList));
        assertTrue("Regular List should be equal to ConcurrentList with same elements", arrayList.equals(listA));

        // Change one element in listB and verify inequality
        listB.set(1, 99);
        assertFalse("Lists with different elements must not be equal", listA.equals(listB));
        assertFalse("Inequality should be symmetric", listB.equals(listA));

        // Compare with null
        assertFalse("List must not be equal to null", listA.equals(null));

        // Compare with an object of a different type
        assertFalse("List must not be equal to an object of a different class", listA.equals("not a list"));
    }
}

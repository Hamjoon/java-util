package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_equals_1_STest {

    @Test
    public void testEquals() {
        // Same instance should be equal to itself
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        listA.add(1);
        listA.add(2);
        listA.add(3);
        assertTrue(listA.equals(listA));

        // Two different instances with identical contents should be equal
        ConcurrentList<Integer> listB = new ConcurrentList<>();
        listB.add(1);
        listB.add(2);
        listB.add(3);
        assertTrue(listA.equals(listB));
        assertTrue(listB.equals(listA));

        // Equality must be symmetric and handle null correctly
        assertFalse(listA.equals(null));

        // Equality must return false for objects of a different type
        assertFalse(listA.equals("not a list"));

        // Different element values -> not equal
        ConcurrentList<Integer> listC = new ConcurrentList<>();
        listC.add(1);
        listC.add(2);
        listC.add(4); // different last element
        assertFalse(listA.equals(listC));

        // Same elements but different order -> not equal
        ConcurrentList<Integer> listD = new ConcurrentList<>();
        listD.add(2);
        listD.add(1);
        listD.add(3);
        assertFalse(listA.equals(listD));
    }
}

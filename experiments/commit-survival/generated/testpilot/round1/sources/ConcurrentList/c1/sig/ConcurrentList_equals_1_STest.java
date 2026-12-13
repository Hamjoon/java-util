package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_equals_1_STest {

    @Test
    public void testEquals() {
        // Same instance – should be true
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        listA.add(10);
        listA.add(20);
        assertTrue("List should be equal to itself", listA.equals(listA));

        // Different instance, same contents – should be true
        ConcurrentList<Integer> listB = new ConcurrentList<>();
        listB.add(10);
        listB.add(20);
        assertTrue("Lists with identical elements in same order should be equal", listA.equals(listB));
        assertTrue("Equality should be symmetric", listB.equals(listA));

        // Different type – should be false
        assertFalse("List should not be equal to an object of another type", listA.equals("not a list"));

        // Null – should be false
        assertFalse("List should not be equal to null", listA.equals(null));

        // Different size – should be false
        ConcurrentList<Integer> listC = new ConcurrentList<>();
        listC.add(10);
        listC.add(20);
        listC.add(30);
        assertFalse("Lists of different sizes should not be equal", listA.equals(listC));

        // Same size, different order – should be false
        ConcurrentList<Integer> listD = new ConcurrentList<>();
        listD.add(20);
        listD.add(10);
        assertFalse("Lists with same elements in different order should not be equal", listA.equals(listD));
    }
}

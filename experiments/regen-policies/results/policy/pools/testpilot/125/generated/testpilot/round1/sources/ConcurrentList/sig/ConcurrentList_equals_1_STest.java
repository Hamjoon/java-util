package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConcurrentList_equals_1_STest {

    @Test
    public void testEquals() {
        // Same instance should be equal to itself
        ConcurrentList<Integer> listSelf = new ConcurrentList<>();
        listSelf.add(1);
        listSelf.add(2);
        assertTrue("List should be equal to itself", listSelf.equals(listSelf));

        // Two ConcurrentLists with identical contents and order should be equal
        ConcurrentList<Integer> listA = new ConcurrentList<>();
        listA.add(1);
        listA.add(2);
        ConcurrentList<Integer> listB = new ConcurrentList<>();
        listB.add(1);
        listB.add(2);
        assertTrue("Two lists with same elements in same order should be equal", listA.equals(listB));
        assertTrue("Symmetry: listB should equal listA", listB.equals(listA));

        // Equality should be false when compared with null
        assertFalse("List should not be equal to null", listA.equals(null));

        // Equality should be false when compared with an object of a different type
        assertFalse("List should not be equal to an object of a different type", listA.equals("not a list"));

        // Lists with same elements but different order should not be equal
        ConcurrentList<Integer> listC = new ConcurrentList<>();
        listC.add(2);
        listC.add(1);
        assertFalse("Lists with same elements in different order should not be equal", listA.equals(listC));

        // ConcurrentList should be equal to a standard List with the same elements and order
        List<Integer> arrayList = new ArrayList<>(Arrays.asList(1, 2));
        assertTrue("ConcurrentList should be equal to a standard List with same contents", listA.equals(arrayList));

        // Verify that the standard List's equals also returns true when compared to ConcurrentList
        // (this is not a requirement of ConcurrentList.equals, but it demonstrates List contract compliance)
        assertTrue("Standard List should be equal to ConcurrentList with same contents", arrayList.equals(listA));
    }
}

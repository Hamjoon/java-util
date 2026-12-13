package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConcurrentList_equals_1_SBUTest {

    @Test
    public void testEquals() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> concurrentList = new ConcurrentList<>();
        concurrentList.add(10);
        concurrentList.add(20);
        concurrentList.add(30);

        // 1. Equality with itself
        assertTrue("ConcurrentList should be equal to itself", concurrentList.equals(concurrentList));

        // 2. Equality with a regular List having the same elements in the same order
        List<Integer> regularList = new ArrayList<>(Arrays.asList(10, 20, 30));
        assertTrue("ConcurrentList should be equal to a List with same elements", concurrentList.equals(regularList));
        // The reverse direction should also be true because ConcurrentList implements List
        assertTrue("List should be equal to ConcurrentList with same elements", regularList.equals(concurrentList));

        // 3. Inequality when the other List has different elements
        List<Integer> differentList = new ArrayList<>(Arrays.asList(10, 20, 99));
        assertFalse("ConcurrentList should not be equal to a List with different elements", concurrentList.equals(differentList));

        // 4. Inequality when the other List has same elements but different order
        List<Integer> reorderedList = new ArrayList<>(Arrays.asList(30, 20, 10));
        assertFalse("ConcurrentList should not be equal to a List with same elements in different order", concurrentList.equals(reorderedList));

        // 5. Equality with null should be false
        assertFalse("ConcurrentList should not be equal to null", concurrentList.equals(null));

        // 6. Equality with an object of unrelated type should be false
        String notAList = "not a list";
        assertFalse("ConcurrentList should not be equal to an object of a different type", concurrentList.equals(notAList));

        // 7. Verify that modifications to the ConcurrentList affect equality
        concurrentList.add(40);
        List<Integer> extendedList = new ArrayList<>(Arrays.asList(10, 20, 30, 40));
        assertTrue("After adding an element, ConcurrentList should equal an extended List with same elements", concurrentList.equals(extendedList));
    }
}

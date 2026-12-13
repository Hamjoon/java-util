package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link SealableNavigableSet#descendingIterator()}.
 */
public class SealableNavigableSet_descendingIterator_18_STest {

    @Test
    public void testDescendingIterator() {
        // Arrange: create a SealableNavigableSet and populate it with a known order.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>();
        set.add(10);
        set.add(20);
        set.add(30);
        set.add(40);
        set.add(50); // natural order will be 10,20,30,40,50

        // Act: obtain the descending iterator and collect the elements it returns.
        Iterator<Integer> descendingIter = set.descendingIterator();
        List<Integer> actualOrder = new ArrayList<>();
        while (descendingIter.hasNext()) {
            actualOrder.add(descendingIter.next());
        }

        // Assert: the iterator should return the elements in reverse natural order.
        List<Integer> expectedOrder = new ArrayList<>();
        expectedOrder.add(50);
        expectedOrder.add(40);
        expectedOrder.add(30);
        expectedOrder.add(20);
        expectedOrder.add(10);

        assertEquals("Descending iterator did not produce the expected order", expectedOrder, actualOrder);
    }
}

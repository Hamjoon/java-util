package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SBUTest {

    @Test
    public void testDescendingIterator() {
        // Create a set that allows null and add elements in natural order
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Obtain the descending iterator and collect its output
        Iterator<String> it = set.descendingIterator();
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }

        // Expected order: null first (because null is considered less than any non‑null element),
        // then the remaining elements in reverse natural order.
        List<String> expected = Arrays.asList(null, "C", "B", "A");
        assertEquals("Descending iterator should return elements in reverse order with null first",
                     expected, actual);

        // Verify that the iterator's remove() method correctly removes an element.
        Iterator<String> it2 = set.descendingIterator();
        while (it2.hasNext()) {
            String val = it2.next();
            if ("C".equals(val)) {
                it2.remove();   // remove "C" via the descending iterator
                break;
            }
        }
        assertFalse("Set should no longer contain 'C' after removal via descending iterator",
                    set.contains("C"));

        // Check the remaining order after removal using the descending view of the set
        List<String> afterRemoval = new ArrayList<>();
        for (String s : set.descendingSet()) {
            afterRemoval.add(s);
        }
        List<String> expectedAfterRemoval = Arrays.asList(null, "B", "A");
        assertEquals("Remaining elements after removal should be in correct descending order",
                     expectedAfterRemoval, afterRemoval);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SUTest {

    @Test
    public void testDescendingIterator() {
        // Arrange: create a set with null and three strings
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Act: obtain the descending iterator and collect the elements
        Iterator<String> it = set.descendingIterator();
        List<String> actualOrder = new ArrayList<>();
        while (it.hasNext()) {
            actualOrder.add(it.next());
        }

        // Assert: the order must be null, C, B, A
        List<String> expectedOrder = Arrays.asList(null, "C", "B", "A");
        assertEquals("Descending iterator returned unexpected order", expectedOrder, actualOrder);

        // Additional checks: iterator should now be exhausted
        assertFalse("Iterator should have no more elements", it.hasNext());

        // Verify that the set still contains all original elements after iteration
        assertTrue(set.containsAll(Arrays.asList("A", "B", "C", null)));
        assertEquals("Set size should remain unchanged after iteration", 4, set.size());

        // Verify that remove works on the descending iterator
        Iterator<String> removableIt = set.descendingIterator();
        assertTrue(removableIt.hasNext());
        assertNull("First element should be null", removableIt.next()); // remove null
        removableIt.remove();
        assertFalse("Set should no longer contain null after removal", set.contains(null));
        assertEquals("Set size should be reduced after removal", 3, set.size());
    }
}

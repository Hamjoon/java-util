package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_descendingSet_9_SBUTest {

    @Test
    public void testDescendingSet() {
        // Create a set that allows nulls and add elements in natural order
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Obtain the descending view
        NavigableSet<String> descending = set.descendingSet();

        // The descending view should be another ConcurrentNavigableSetNullSafe instance
        assertTrue(descending instanceof ConcurrentNavigableSetNullSafe);

        // Size must be preserved
        assertEquals(4, descending.size());

        // Verify iteration order: null first, then C, B, A
        List<String> actualOrder = new ArrayList<>();
        for (String s : descending) {
            actualOrder.add(s);
        }
        List<String> expectedOrder = Arrays.asList(null, "C", "B", "A");
        assertEquals(expectedOrder, actualOrder);

        // first() should be null, last() should be "A"
        assertNull(descending.first());
        assertEquals("A", descending.last());

        // Removing null via the descending set must affect the original set
        assertTrue(descending.remove(null));
        assertFalse(set.contains(null));
        assertFalse(descending.contains(null));
        assertEquals(3, descending.size());

        // Adding a new element via the descending set must be reflected in the original set
        assertTrue(descending.add("D"));
        assertTrue(set.contains("D"));

        // After adding "D", descending order should be D, C, B, A
        List<String> afterAdd = new ArrayList<>();
        descending.forEach(afterAdd::add);
        List<String> expectedAfterAdd = Arrays.asList("D", "C", "B", "A");
        assertEquals(expectedAfterAdd, afterAdd);
    }
}

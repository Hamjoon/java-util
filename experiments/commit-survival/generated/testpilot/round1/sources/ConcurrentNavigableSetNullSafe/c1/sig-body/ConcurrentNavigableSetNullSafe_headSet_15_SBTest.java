package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.Arrays;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_headSet_15_SBTest {

    @Test
    public void testHeadSet() {
        // Arrange – create a backing concurrent navigable set and wrap it
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act – obtain a headSet view up to element 4 (exclusive)
        SortedSet<Integer> head = set.headSet(4);

        // Assert – the view contains the expected elements
        assertEquals("headSet should contain three elements", 3, head.size());
        assertTrue("headSet should contain 1,2,3", head.containsAll(Arrays.asList(1, 2, 3)));
        assertFalse("headSet should not contain the toElement itself (4)", head.contains(4));

        // The view must be live – changes in the backing set are reflected
        backing.add(0);
        assertTrue("headSet should reflect newly added element 0", head.contains(0));

        // The view must be live in the opposite direction – removals affect the backing set
        head.remove(2);
        assertFalse("Removing from headSet must remove from the backing set", backing.contains(2));

        // Verify that passing a null argument throws NullPointerException (as per NavigableSet contract)
        try {
            set.headSet(null);
            fail("Expected NullPointerException when toElement is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_remove_20_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Act & Assert: remove an existing element
        boolean removedExisting = list.remove(Integer.valueOf(2));
        assertTrue("remove should return true for an element that exists", removedExisting);
        assertFalse("list should no longer contain the removed element", list.contains(2));
        assertEquals("list size should decrement after successful removal", 2, list.size());

        // Act & Assert: attempt to remove a non‑existing element
        boolean removedMissing = list.remove(Integer.valueOf(99));
        assertFalse("remove should return false when the element is not present", removedMissing);
        assertEquals("list size should remain unchanged after failed removal", 2, list.size());

        // Additional sanity check: ensure remaining elements are still present and in order
        assertTrue("list should still contain element 1", list.contains(1));
        assertTrue("list should still contain element 3", list.contains(3));
        assertEquals("first element should be 1", Integer.valueOf(1), list.get(0));
        assertEquals("second element should be 3", Integer.valueOf(3), list.get(1));
    }
}

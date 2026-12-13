package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;

public class ConcurrentList_removeAll_21_SUTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3, 4));

        // Act: remove a mix of present and absent elements
        boolean changed = list.removeAll(Arrays.asList(2, 4, 5));

        // Assert: the method reports a change and only the expected elements remain
        assertTrue("removeAll should return true when the list is modified", changed);
        assertEquals("List size should be 2 after removal", 2, list.size());
        assertThat("Remaining elements should be 1 and 3 in order", list, Matchers.contains(1, 3));

        // Act: attempt to remove elements that are not present
        boolean unchanged = list.removeAll(Collections.singleton(10));

        // Assert: the method reports no change and the list stays the same
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("List size should remain 2", 2, list.size());
        assertThat("List contents should still be 1 and 3", list, Matchers.contains(1, 3));
    }
}

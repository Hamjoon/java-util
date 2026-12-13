package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link ConcurrentList#removeAll(Collection)}.
 */
public class ConcurrentList_removeAll_21_STest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a list with duplicate and distinct elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(2); // duplicate element

        // Act: remove a collection that contains an element present (2) and one absent (4)
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        boolean changed = list.removeAll(toRemove);

        // Assert: the method reports a change and all occurrences of 2 are gone
        assertTrue("removeAll should return true when the list is modified", changed);
        assertEquals("List size should be 2 after removing all 2s", 2, list.size());
        assertThat("Remaining elements should be 1 and 3 in order", list, Matchers.contains(1, 3));

        // Act: attempt to remove the same collection again – nothing should be removed
        boolean changedAgain = list.removeAll(toRemove);

        // Assert: no change reported and list stays the same
        assertFalse("removeAll should return false when no elements are removed", changedAgain);
        assertEquals("List size should remain unchanged", 2, list.size());
        assertThat("List contents should still be 1 and 3", list, Matchers.contains(1, 3));

        // Act: remove with an empty collection
        boolean changedEmpty = list.removeAll(Collections.emptyList());

        // Assert: no change reported
        assertFalse("removeAll with an empty collection should return false", changedEmpty);
        assertEquals("List size should still be 2", 2, list.size());

        // Act & Assert: passing null should throw NullPointerException
        try {
            list.removeAll(null);
            fail("removeAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

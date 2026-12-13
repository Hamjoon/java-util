package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.SortedSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SUTest {

    @Test
    public void testHeadSet() {
        // Arrange: create a set that contains several integers and a null element.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(java.util.Arrays.asList(1, 3, 5, 7, null));

        // Act: obtain a headSet view for elements less than 4 (exclusive).
        SortedSet<Integer> head = set.headSet(4);

        // Assert: the head set must contain exactly 1 and 3, in any order, and nothing else.
        assertThat("head set size", head.size(), is(2));
        assertThat("head set contents", head, containsInAnyOrder(1, 3));
        assertFalse("head set must not contain null", head.contains(null));

        // The head set is a live view – removing an element from it removes it from the backing set.
        assertTrue("remove should succeed", head.remove(1));
        assertFalse("original set should no longer contain 1", set.contains(1));
        assertThat("head set now contains only 3", head, contains(3));

        // Adding an element through the head set adds it to the backing set as long as it respects the bound.
        head.add(2);
        assertTrue("original set should now contain 2", set.contains(2));
        assertThat("head set should now contain 2 and 3", head, containsInAnyOrder(2, 3));

        // Adding an element that violates the headSet bound should throw IllegalArgumentException.
        try {
            head.add(5);
            fail("Adding element 5 (>= toElement) should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Verify that the original set still contains the null element and the elements >4.
        assertTrue("original set must still contain null", set.contains(null));
        assertTrue("original set must still contain 5", set.contains(5));
        assertTrue("original set must still contain 7", set.contains(7));
    }
}

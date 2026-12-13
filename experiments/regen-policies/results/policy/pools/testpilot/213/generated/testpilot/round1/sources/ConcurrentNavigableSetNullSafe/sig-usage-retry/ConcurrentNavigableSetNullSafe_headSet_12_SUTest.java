package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.NavigableSet;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConcurrentNavigableSetNullSafe_headSet_12_SUTest {

    @Test
    public void testHeadSet() {
        // Create a set that allows null values and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Exclusive headSet – should contain elements strictly less than 5
        // (the implementation does not include null in range views)
        NavigableSet<Integer> headExclusive = set.headSet(5, false);
        assertEquals("Exclusive headSet size", 2, headExclusive.size());
        assertThat("Exclusive headSet contents", headExclusive,
                Matchers.containsInAnyOrder(1, 3));

        // Inclusive headSet – should contain elements less than or equal to 5
        // (null is not part of the view)
        NavigableSet<Integer> headInclusive = set.headSet(5, true);
        assertEquals("Inclusive headSet size", 3, headInclusive.size());
        assertThat("Inclusive headSet contents", headInclusive,
                Matchers.containsInAnyOrder(1, 3, 5));

        // Verify that the headSet views stay in sync with the backing set
        set.remove(1);
        assertFalse("Removed element should disappear from exclusive view", headExclusive.contains(1));
        assertFalse("Removed element should disappear from inclusive view", headInclusive.contains(1));

        // Adding through the exclusive view should affect the backing set and both views
        headExclusive.add(2);
        assertTrue("Element added via exclusive view should appear in backing set", set.contains(2));
        assertTrue("Element added via exclusive view should appear in inclusive view", headInclusive.contains(2));

        // Adding an element equal to the exclusive bound should fail
        try {
            headExclusive.add(5);
            fail("Adding element equal to exclusive bound must throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}

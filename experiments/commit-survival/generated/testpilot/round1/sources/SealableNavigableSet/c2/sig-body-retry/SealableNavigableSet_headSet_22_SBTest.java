package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.Arrays;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object)}.
 */
public class SealableNavigableSet_headSet_22_SBTest {

    @Test
    public void testHeadSet() {
        // Create a sealable navigable set and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Obtain a headSet view that is exclusive of the toElement (4).
        SortedSet<Integer> head = set.headSet(4);

        // The view should contain exactly the elements less than 4.
        assertEquals("Head set size should be 3", 3, head.size());
        assertThat("Head set contents", head, Matchers.contains(1, 2, 3));

        // The view is live – modifications affect the backing set.
        head.add(0);
        assertTrue("Backing set should contain element added via headSet", set.contains(0));
        assertTrue("Head set should reflect the newly added element", head.contains(0));

        // Adding an element equal to the exclusive bound must fail.
        try {
            head.add(4);
            fail("Adding the exclusive bound element should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Adding null should throw NullPointerException (TreeSet behavior).
        try {
            head.add(null);
            fail("Adding null should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // Requesting a headSet with a null toElement should also throw NPE.
        try {
            set.headSet(null);
            fail("headSet(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}

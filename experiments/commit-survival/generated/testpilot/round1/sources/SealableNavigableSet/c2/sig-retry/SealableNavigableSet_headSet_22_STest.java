package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#headSet(Object)}.
 */
public class SealableNavigableSet_headSet_22_STest {

    @Test
    public void testHeadSet() {
        // Create a mutable SealableNavigableSet backed by a TreeSet
        // Explicitly specify the generic type arguments for both the set and the backing TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set
        set.add(1);
        set.add(3);
        set.add(5);
        set.add(7);

        // Obtain a headSet view for elements less than 5
        SortedSet<Integer> head = set.headSet(5);

        // The head set should contain 1 and 3 only
        assertEquals("Head set size should be 2", 2, head.size());
        assertThat("Head set contents", head, Matchers.containsInAnyOrder(1, 3));
        assertFalse("Head set must not contain the toElement (5)", head.contains(5));

        // Modifying the head set must affect the original set (view semantics)
        head.add(2);
        assertTrue("Original set must contain element added via head set", set.contains(2));
        assertTrue("Head set must contain the newly added element", head.contains(2));

        // Removing an element via the head set must also remove it from the original set
        head.remove(1);
        assertFalse("Original set must no longer contain element removed via head set", set.contains(1));
        assertFalse("Head set must no longer contain the removed element", head.contains(1));

        // Verify that a headSet with a non‑present toElement works as expected
        SortedSet<Integer> head6 = set.headSet(6);
        // Current elements in set are {2,3,5,7}
        assertThat("Head set for toElement 6 should contain 2,3,5", head6,
                Matchers.containsInAnyOrder(2, 3, 5));
        assertFalse("Head set for toElement 6 must not contain 7", head6.contains(7));
    }
}

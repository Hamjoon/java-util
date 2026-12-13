package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_STest {

    @Test
    public void testHeadSet() {
        // ----- set‑up -------------------------------------------------------
        // underlying concurrent navigable set
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // ----- normal (non‑null) argument ----------------------------------
        SortedSet<Integer> head = safeSet.headSet(4); // exclusive upper bound

        // expected elements are those strictly less than 4
        assertEquals("headSet should contain three elements", 3, head.size());
        assertThat("headSet should contain 1,2,3", head, Matchers.contains(1, 2, 3));

        // verify that the returned set is a view – changes in the backing set
        // are reflected in the view
        backing.add(0);
        assertTrue("head view should now contain 0", head.contains(0));
        assertTrue("safeSet should now contain 0", safeSet.contains(0));
        assertEquals("headSet size should now be four", 4, head.size());

        // ----- null argument ------------------------------------------------
        SortedSet<Integer> headNull = safeSet.headSet(null);

        // According to the contract of ConcurrentNavigableSetNullSafe, a null
        // argument must not throw NPE but instead return an empty set.
        assertNotNull("headSet(null) must not return null", headNull);
        assertTrue("headSet(null) should be empty", headNull.isEmpty());
    }
}

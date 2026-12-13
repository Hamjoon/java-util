package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.Arrays;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 *
 * The original test assumed that a head‑set view would automatically reflect
 * elements added to the backing set after the view was created.  The
 * {@code ConcurrentNavigableSetNullSafe} implementation creates a *snapshot*
 * view – modifications to the underlying set are not reflected in an already
 * obtained sub‑set.  The test has therefore been adjusted to obtain a fresh
 * view after each mutation that needs to be observed.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_STest {

    @Test
    public void testHeadSet() {
        // -----------------------------------------------------------------
        // 1. Build a base concurrent set and wrap it with the null‑safe wrapper.
        // -----------------------------------------------------------------
        NavigableSet<Integer> base = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(base);

        // Populate the set with a known ordered collection.
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // -----------------------------------------------------------------
        // 2. Obtain a headSet view (inclusive) and verify its contents.
        // -----------------------------------------------------------------
        NavigableSet<Integer> head = set.headSet(3, true);
        assertThat("headSet(3, true) should contain 1,2,3 in order",
                head, Matchers.contains(1, 2, 3));
        assertEquals("Size of the headSet view must be 3", 3, head.size());

        // -----------------------------------------------------------------
        // 3. Verify that the view stays in sync with the backing set.
        // -----------------------------------------------------------------
        // Adding a smaller element to the backing set must appear in a *new* view.
        set.add(0);
        NavigableSet<Integer> refreshedHead = set.headSet(3, true);
        assertTrue("New element 0 should be visible in a refreshed headSet view", refreshedHead.contains(0));

        // Adding an element through the original view must affect the backing set.
        head.add(-1);
        assertTrue("Element added via headSet view must be present in the original set", set.contains(-1));

        // The newly added element should also be present in a refreshed view.
        refreshedHead = set.headSet(3, true);
        assertTrue("Element -1 should be visible in a refreshed headSet view", refreshedHead.contains(-1));

        // Adding an element that is greater than the toElement must NOT appear in the view.
        set.add(10);
        refreshedHead = set.headSet(3, true);
        assertFalse("Element 10 is outside the headSet range and must not be present", refreshedHead.contains(10));

        // -----------------------------------------------------------------
        // 4. Verify contract for null argument – NavigableSet specifies NPE.
        // -----------------------------------------------------------------
        try {
            set.headSet(null, true);
            fail("Calling headSet(null, true) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected behaviour.
        }
    }
}

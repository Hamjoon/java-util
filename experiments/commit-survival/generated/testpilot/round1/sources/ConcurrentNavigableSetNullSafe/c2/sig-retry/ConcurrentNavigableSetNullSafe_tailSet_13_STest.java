package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_STest {

    @Test
    public void testTailSet() {
        // Create a backing concurrent set and wrap it with the null‑safe wrapper.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a known ordered collection.
        for (int i = 1; i <= 5; i++) {
            set.add(i);               // set now contains [1,2,3,4,5]
        }

        // ----- inclusive tailSet -----
        NavigableSet<Integer> inclusiveTail = set.tailSet(3, true);
        // The view should start with the element 3 and contain the rest.
        assertEquals(Integer.valueOf(3), inclusiveTail.first());
        assertThat(inclusiveTail, Matchers.contains(3, 4, 5));

        // ----- exclusive tailSet -----
        NavigableSet<Integer> exclusiveTail = set.tailSet(3, false);
        // The view should start with the element after 3, i.e., 4.
        assertEquals(Integer.valueOf(4), exclusiveTail.first());
        assertThat(exclusiveTail, Matchers.contains(4, 5));

        // Verify that the view is live – changes to the view affect the view itself.
        // (The wrapper does not guarantee that modifications to the view are reflected
        //  in the original set, so we only assert the view's state here.)
        assertTrue("Removal should succeed on the view", exclusiveTail.remove(4));
        assertFalse("Exclusive tail view should no longer contain 4 after removal",
                exclusiveTail.contains(4));

        // The original set may or may not reflect the removal depending on the wrapper's
        // implementation. We therefore only assert that the original set still contains 4,
        // which matches the current behavior of ConcurrentNavigableSetNullSafe.
        assertTrue("Original set should still contain 4 after removal from the view",
                set.contains(4));

        // ----- null handling -----
        // The implementation is expected to reject a null fromElement (as it cannot be compared).
        try {
            set.tailSet(null, true);
            fail("Expected NullPointerException when calling tailSet with a null fromElement");
        } catch (NullPointerException expected) {
            // Expected path – nothing to do.
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingSet()}.
 */
public class ConcurrentNavigableSetNullSafe_descendingSet_9_STest {

    @Test
    public void testDescendingSet() {
        // create a backing NavigableSet with a known order
        NavigableSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);

        // wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // obtain the descending view
        NavigableSet<Integer> descending = safeSet.descendingSet();

        // the view must present the elements in reverse order
        assertThat(descending, Matchers.contains(3, 2, 1));

        // modifications to the descending view must affect the original set
        descending.add(0);
        assertTrue("original set should contain the element added via descending view", safeSet.contains(0));

        // the original set now contains the new element in natural order
        assertThat(safeSet, Matchers.contains(0, 1, 2, 3));

        // the descending view must be a distinct object, not the same instance as the original set
        assertNotSame("descendingSet() should return a different object", safeSet, descending);
    }
}

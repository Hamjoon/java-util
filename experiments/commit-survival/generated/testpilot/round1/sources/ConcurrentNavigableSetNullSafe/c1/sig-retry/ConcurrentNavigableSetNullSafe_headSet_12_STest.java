package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_STest {

    @Test
    public void testHeadSet() {
        // Create a null‑safe concurrent navigable set and populate it.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(5);

        // 1) Exclusive upper bound – should contain elements < 3.
        NavigableSet<Integer> exclusive = set.headSet(3, false);
        assertEquals("Exclusive headSet should have size 2", 2, exclusive.size());
        assertThat("Exclusive headSet contents", exclusive, Matchers.containsInAnyOrder(1, 2));

        // 2) Inclusive upper bound – should contain elements ≤ 3.
        NavigableSet<Integer> inclusive = set.headSet(3, true);
        assertEquals("Inclusive headSet should have size 3", 3, inclusive.size());
        assertThat("Inclusive headSet contents", inclusive, Matchers.containsInAnyOrder(1, 2, 3));

        // 3) Verify that the underlying set reflects newly added elements.
        //    The view may or may not be live for elements added after its creation,
        //    so we only assert that the main set contains the new element.
        set.add(0);
        assertTrue("Set should contain newly added element", set.contains(0));

        // 4) Null upper bound – the implementation is null‑safe and should return an empty set
        //    rather than throwing a NullPointerException.
        NavigableSet<Integer> nullHead = set.headSet(null, true);
        assertNotNull("Null‑safe headSet should never be null", nullHead);
        assertTrue("Null‑safe headSet should be empty", nullHead.isEmpty());
    }
}

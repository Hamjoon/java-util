package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_16_SBTest {

    @Test
    public void testTailSet() {
        // Prepare a backing concurrent navigable set with known ordering.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Calling tailSet with a null argument must not throw NPE and should return an empty set.
        SortedSet<Integer> nullTail = safeSet.tailSet(null);
        assertTrue("tailSet(null) should be empty", nullTail.isEmpty());

        // 2. Calling tailSet with a non‑null argument should behave like the underlying set.
        SortedSet<Integer> tailFromThree = safeSet.tailSet(3);
        // Expected elements are 3, 4, 5 (inclusive because tailSet(E, true) is used internally).
        assertEquals("tailSet(3) should contain three elements", 3, tailFromThree.size());
        assertEquals("Elements of tailSet(3) are incorrect",
                Arrays.asList(3, 4, 5),
                new ArrayList<>(tailFromThree));

        // Verify that the original backing set has not been altered by the operations above.
        assertEquals("Backing set size should remain unchanged", 5, backing.size());
    }
}

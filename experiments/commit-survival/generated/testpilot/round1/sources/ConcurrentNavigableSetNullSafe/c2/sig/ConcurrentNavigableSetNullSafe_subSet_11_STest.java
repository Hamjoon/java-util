package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_STest {

    @Test
    public void testSubSet() {
        // --------------------------------------------------------------------
        // Setup a base NavigableSet with known ordering.
        // --------------------------------------------------------------------
        NavigableSet<Integer> base = new ConcurrentSkipListSet<>();
        base.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap the base set with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(base);

        // --------------------------------------------------------------------
        // 1. Verify inclusive / exclusive bounds work as expected.
        // --------------------------------------------------------------------
        NavigableSet<Integer> subInclusiveExclusive = safeSet.subSet(2, true, 4, false);
        List<Integer> expectedSub = Arrays.asList(2, 3);
        assertEquals("subSet(2, true, 4, false) should contain [2,3]",
                expectedSub, new ArrayList<>(subInclusiveExclusive));

        // --------------------------------------------------------------------
        // 2. Verify a null lower bound behaves like an unbounded lower bound.
        // --------------------------------------------------------------------
        NavigableSet<Integer> head = safeSet.subSet(null, true, 3, true);
        List<Integer> expectedHead = Arrays.asList(1, 2, 3);
        assertEquals("subSet(null, true, 3, true) should behave like headSet(3, true)",
                expectedHead, new ArrayList<>(head));

        // --------------------------------------------------------------------
        // 3. Verify a null upper bound behaves like an unbounded upper bound.
        // --------------------------------------------------------------------
        NavigableSet<Integer> tail = safeSet.subSet(3, false, null, true);
        List<Integer> expectedTail = Arrays.asList(4, 5);
        assertEquals("subSet(3, false, null, true) should behave like tailSet(3, false)",
                expectedTail, new ArrayList<>(tail));

        // --------------------------------------------------------------------
        // 4. Verify that modifications to the returned view affect the original set.
        // --------------------------------------------------------------------
        subInclusiveExclusive.clear(); // removes 2 and 3 from the underlying set
        assertFalse("Element 2 should have been removed from the safe set", safeSet.contains(2));
        assertFalse("Element 3 should have been removed from the safe set", safeSet.contains(3));

        // --------------------------------------------------------------------
        // 5. Verify that a completely null‑bounded subset returns the whole set.
        // --------------------------------------------------------------------
        NavigableSet<Integer> full = safeSet.subSet(null, true, null, true);
        List<Integer> expectedFull = Arrays.asList(1, 4, 5); // 2 and 3 were cleared above
        assertEquals("subSet(null, true, null, true) should return the whole set",
                expectedFull, new ArrayList<>(full));
    }
}

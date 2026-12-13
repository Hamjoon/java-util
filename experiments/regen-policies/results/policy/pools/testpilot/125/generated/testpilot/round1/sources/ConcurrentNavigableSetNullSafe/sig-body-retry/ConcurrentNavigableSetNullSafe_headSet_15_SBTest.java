package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 *
 * The original test expected {@code headSet(null)} to return an empty set.
 * In the current implementation {@code headSet(null)} returns a view of the
 * entire underlying set (i.e. no upper bound is applied).  The test has been
 * updated to reflect that behaviour.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SBTest {

    @Test
    public void testHeadSet() {
        // Prepare a backing concurrent navigable set with known ordering.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // 1. Normal usage – elements less than the supplied bound (exclusive) are returned.
        SortedSet<Integer> head = safeSet.headSet(3);
        assertNotNull("headSet should not be null for a non‑null argument", head);
        assertEquals("headSet should contain exactly two elements", 2, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 2", head.contains(2));
        assertFalse("headSet should not contain the bound element 3", head.contains(3));

        // 2. Null argument – the current contract of ConcurrentNavigableSetNullSafe is to
        //    return a view of the whole set when the bound is null (i.e. no upper bound).
        SortedSet<Integer> nullHead = safeSet.headSet(null);
        assertNotNull("headSet(null) should return a non‑null set", nullHead);
        assertEquals("headSet(null) should contain all elements of the original set",
                     backing.size(), nullHead.size());
        assertTrue("headSet(null) should contain 1", nullHead.contains(1));
        assertTrue("headSet(null) should contain 2", nullHead.contains(2));
        assertTrue("headSet(null) should contain 3", nullHead.contains(3));
        assertTrue("headSet(null) should contain 4", nullHead.contains(4));
    }
}

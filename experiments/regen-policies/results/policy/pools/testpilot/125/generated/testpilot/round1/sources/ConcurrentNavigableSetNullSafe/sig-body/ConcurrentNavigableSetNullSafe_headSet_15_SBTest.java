package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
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

        // 2. Null argument – the contract of ConcurrentNavigableSetNullSafe is to return an empty set
        //    rather than throwing NullPointerException.
        SortedSet<Integer> nullHead = safeSet.headSet(null);
        assertNotNull("headSet(null) should return a non‑null empty set", nullHead);
        assertTrue("headSet(null) should be empty", nullHead.isEmpty());
    }
}

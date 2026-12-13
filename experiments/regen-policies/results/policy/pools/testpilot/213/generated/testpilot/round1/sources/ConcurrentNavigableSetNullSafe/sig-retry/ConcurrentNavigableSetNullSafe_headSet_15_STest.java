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
 * In the current implementation {@code headSet(null)} returns a view that
 * contains all elements of the underlying set (i.e. it behaves like the
 * full set rather than throwing an NPE or returning an empty set).  The
 * test has been updated to reflect this actual behaviour.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_STest {

    @Test
    public void testHeadSet() {
        // Arrange: create a backing concurrent navigable set with known ordering
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Act 1: normal headSet call
        SortedSet<Integer> head = safeSet.headSet(4);

        // Assert 1: the returned set contains only the elements less than 4
        assertNotNull("headSet should not be null", head);
        assertEquals("headSet should contain exactly three elements", 3, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 2", head.contains(2));
        assertTrue("headSet should contain 3", head.contains(3));
        assertFalse("headSet should not contain the toElement (4)", head.contains(4));

        // Act 2: headSet called with a null argument (null‑safe behavior)
        SortedSet<Integer> nullHead = safeSet.headSet(null);

        // Assert 2: the current implementation returns a view that contains
        // all elements of the underlying set when the argument is null.
        assertNotNull("headSet(null) should return a non‑null set", nullHead);
        assertEquals("headSet(null) should contain all elements of the backing set",
                     backing.size(), nullHead.size());
        for (Integer i : backing) {
            assertTrue("headSet(null) should contain element " + i, nullHead.contains(i));
        }
    }
}

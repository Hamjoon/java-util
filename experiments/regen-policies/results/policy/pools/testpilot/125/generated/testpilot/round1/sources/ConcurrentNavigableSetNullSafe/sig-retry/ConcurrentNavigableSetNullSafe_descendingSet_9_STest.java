package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Iterator;
import java.util.Collection;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#descendingSet()}.
 */
public class ConcurrentNavigableSetNullSafe_descendingSet_9_STest {

    @Test
    public void testDescendingSet() {
        // ----- Normal (non‑null) backing set ---------------------------------
        // Create a backing NavigableSet with a known order.
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);

        // Wrap it with the null‑safe decorator.
        ConcurrentNavigableSetNullSafe<Integer> safe = new ConcurrentNavigableSetNullSafe<>(backing);

        // Obtain the descending view.
        NavigableSet<Integer> descending = safe.descendingSet();

        // The view must not be null.
        assertNotNull("descendingSet() returned null", descending);

        // Verify the order is the reverse of the backing set.
        Iterator<Integer> it = descending.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(1), it.next());
        assertFalse(it.hasNext());

        // Adding through the descending view must affect the backing set.
        boolean added = descending.add(4);
        assertTrue("Element should be added via descending view", added);
        assertTrue("Backing set must contain the newly added element", backing.contains(4));

        // The descending view must now start with the newly added highest element.
        it = descending.iterator();
        assertEquals(Integer.valueOf(4), it.next());

        // ----- Null backing set (null‑safe behaviour) -------------------------
        // Construct the wrapper with a null backing set.
        // The cast removes the ambiguity between the Comparator and Collection constructors.
        ConcurrentNavigableSetNullSafe<String> nullSafe =
                new ConcurrentNavigableSetNullSafe<>((Collection<String>) null);

        // descendingSet() must still return a non‑null, empty NavigableSet.
        NavigableSet<String> nullDescending = nullSafe.descendingSet();
        assertNotNull("descendingSet() on null backing set returned null", nullDescending);
        assertTrue("descendingSet() on null backing set should be empty", nullDescending.isEmpty());

        // Adding to the null‑safe descending set must not throw and must be a no‑op.
        // (The contract of the class is to be null‑safe; we simply verify that the call
        // does not cause an exception and the set remains empty.)
        nullDescending.add("test");
        assertTrue("null‑safe descending set should remain empty after add", nullDescending.isEmpty());
    }
}

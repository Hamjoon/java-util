package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#iterator()}.
 */
public class ConcurrentNavigableSetNullSafe_iterator_8_SUTest {

    @Test
    public void testIterator() {
        // Create a set and add a few elements (unsorted order on purpose)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.add("b");
        set.add("a");
        set.add("c");

        // Obtain an iterator – it should reflect the current snapshot of the set
        Iterator<String> it = set.iterator();

        // Collect elements from the iterator
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The set is a NavigableSet, so iteration must be in natural (sorted) order
        assertThat(iterated, Matchers.contains("a", "b", "c"));

        // Verify that the iterator is read‑only: remove() should throw UnsupportedOperationException
        Iterator<String> it2 = set.iterator();
        assertTrue(it2.hasNext());
        it2.next();
        try {
            it2.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Ensure the iterator is a snapshot: modifications after iterator creation must not affect it
        Iterator<String> snapshotIt = set.iterator(); // snapshot at this point (a,b,c)
        set.add("d"); // modify the underlying set after snapshot iterator obtained
        List<String> snapshotElements = new ArrayList<>();
        while (snapshotIt.hasNext()) {
            snapshotElements.add(snapshotIt.next());
        }
        // The snapshot iterator must not contain the newly added element "d"
        assertThat(snapshotElements, Matchers.contains("a", "b", "c"));
        // The set itself now contains "d"
        assertTrue(set.contains("d"));
    }
}

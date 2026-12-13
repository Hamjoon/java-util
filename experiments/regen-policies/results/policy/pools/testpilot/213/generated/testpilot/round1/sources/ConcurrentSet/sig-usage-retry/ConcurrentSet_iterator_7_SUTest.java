package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests the weakly‑consistent behavior of the iterator returned by {@link ConcurrentSet#iterator()}.
 * The iterator is expected to be *live* (i.e., it may reflect modifications made after its creation)
 * but must never throw {@link java.util.ConcurrentModificationException} and must not support
 * element removal via {@code Iterator.remove()}.
 */
public class ConcurrentSet_iterator_7_SUTest {

    @Test
    public void testIteratorWeakConsistency() {
        // Create a set with three elements.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Obtain an iterator – this captures a weakly‑consistent view of the set.
        Iterator<String> snapshotIt = set.iterator();

        // Mutate the set after the iterator has been created.
        set.add("D");
        set.remove("A");

        // Collect the elements seen by the iterator.
        Set<String> iterated = new HashSet<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }

        // The iterator must contain at least the elements that were present when it was created.
        // It may also contain elements added later (e.g., "D") and may or may not reflect removals.
        Set<String> expectedBase = new HashSet<>(Arrays.asList("A", "B", "C"));
        assertTrue("Iterator should contain all elements that existed at creation time",
                iterated.containsAll(expectedBase));

        // The iterator must not support element removal.
        Iterator<String> it = set.iterator();
        assertTrue("Iterator should have at least one element", it.hasNext());
        it.next(); // advance to a valid element
        try {
            it.remove();
            fail("Iterator.remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expectedException) {
            // Expected behavior – do nothing.
        }
    }
}

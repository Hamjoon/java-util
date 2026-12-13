package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests the snapshot behavior and immutability of the iterator returned by {@link ConcurrentSet#iterator()}.
 */
public class ConcurrentSet_iterator_7_SUTest {

    @Test
    public void testIterator() {
        // Create a set with three elements.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Obtain an iterator – this should capture a snapshot of the current contents.
        Iterator<String> snapshotIt = set.iterator();

        // Mutate the set after the iterator has been created.
        set.add("D");
        set.remove("A");

        // Collect the elements seen by the iterator.
        Set<String> iterated = new HashSet<>();
        while (snapshotIt.hasNext()) {
            iterated.add(snapshotIt.next());
        }

        // The iterator must reflect the state of the set at the moment it was created,
        // i.e., it should contain exactly the original three elements.
        Set<String> expected = new HashSet<>(Arrays.asList("A", "B", "C"));
        assertEquals("Iterator should return a snapshot of the set at creation time", expected, iterated);

        // Verify that the iterator does not support element removal.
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

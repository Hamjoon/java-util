package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;

public class CompactSet_iterator_4_SBTest {

    @Test
    public void testIterator() {
        // Prepare a CompactSet with three distinct elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals(3, set.size());

        // 1. Verify that calling remove() before next() throws IllegalStateException
        Iterator<Integer> illegalIter = set.iterator();
        try {
            illegalIter.remove();
            fail("Expected IllegalStateException when remove() is called before next()");
        } catch (IllegalStateException e) {
            // expected exception
        }

        // 2. Normal iteration and removal via iterator
        Iterator<Integer> iter = set.iterator();
        assertTrue("Iterator should have a next element", iter.hasNext());

        // Capture the first element returned by next()
        Integer first = iter.next();
        assertNotNull("First element returned by iterator should not be null", first);

        // Remove the element just returned
        iter.remove();

        // The set should no longer contain the removed element and size should decrease
        assertFalse("Set should not contain the removed element", set.contains(first));
        assertEquals("Set size should be reduced after removal", 2, set.size());

        // Collect the remaining elements via the same iterator
        Set<Integer> remainingFromIter = new HashSet<>();
        while (iter.hasNext()) {
            remainingFromIter.add(iter.next());
        }

        // The remaining elements observed by the iterator should match the current set contents
        assertEquals("Remaining elements from iterator should equal the set's contents", set, remainingFromIter);
    }
}

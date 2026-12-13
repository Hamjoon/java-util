package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Tests for {@link CompactSet#iterator()}.
 */
public class CompactSet_iterator_12_STest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain an iterator and walk through all elements
        Iterator<String> it = set.iterator();
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            String element = it.next();
            // each element should be non‑null and unique in the iteration
            assertNotNull("Iterator returned null element", element);
            assertTrue("Duplicate element encountered during iteration", iterated.add(element));
        }

        // Assert: the iterator must have visited every element in the set
        assertEquals("Iterator did not return all elements", set, iterated);

        // Verify that calling next() after exhaustion throws NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() after iterator is exhausted");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // Verify that remove() works on the iterator
        // Obtain a fresh iterator, remove the first element returned
        Iterator<String> remover = set.iterator();
        assertTrue("Iterator should have at least one element", remover.hasNext());
        String first = remover.next();
        remover.remove(); // remove the element we just retrieved

        // The set should now be one element smaller and no longer contain the removed element
        assertEquals("Set size should have decreased after remove()", 2, set.size());
        assertFalse("Set should not contain the element that was removed via iterator", set.contains(first));

        // Ensure the remaining elements are still present
        for (String remaining : set) {
            assertTrue("Remaining element missing from original collection", iterated.contains(remaining));
        }
    }
}

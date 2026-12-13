package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentSet#iterator()}.
 */
public class ConcurrentSet_iterator_7_STest {

    @Test
    public void testIterator() {
        // Arrange: create a set with a few distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain an iterator and walk through all elements
        Iterator<String> iterator = set.iterator();
        Set<String> iterated = new HashSet<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // Assert: the iterator must have visited every element (order is not guaranteed)
        assertEquals("Iterator should have visited all elements", set, iterated);
        assertFalse("Iterator should report no more elements after full traversal", iterator.hasNext());

        // Additional contract: the iterator returned by ConcurrentSet does not support remove()
        iterator = set.iterator(); // get a fresh iterator
        assertTrue("Iterator should have at least one element", iterator.hasNext());
        iterator.next(); // advance to first element
        try {
            iterator.remove();
            fail("Calling remove() on ConcurrentSet iterator should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path – test passes
        }
    }
}

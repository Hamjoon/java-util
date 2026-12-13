package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentSet}.
 */
public class ConcurrentSet_iterator_7_STest {

    @Test
    public void testIterator() {
        // Arrange – create a set with three distinct elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act – obtain an iterator
        Iterator<String> it = set.iterator();

        // The iterator must report that elements are present
        assertTrue("Iterator should have at least one element", it.hasNext());

        // Capture the first element and remove it via the iterator
        String first = it.next();
        assertNotNull("First element returned by iterator must not be null", first);
        it.remove(); // remove the element we just retrieved

        // Assert – the set no longer contains the removed element and its size decreased
        assertFalse("Set should no longer contain the removed element", set.contains(first));
        assertEquals("Set size should be 2 after removal", 2, set.size());

        // Collect the remaining elements returned by the iterator
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The remaining elements reported by the iterator must match the current set contents
        assertEquals("Remaining iterated elements must equal the set's contents", set, iterated);

        // After exhaustion, hasNext must be false and next() must throw NoSuchElementException
        assertFalse("Iterator should be exhausted", it.hasNext());
        try {
            it.next();
            fail("Calling next() on an exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}

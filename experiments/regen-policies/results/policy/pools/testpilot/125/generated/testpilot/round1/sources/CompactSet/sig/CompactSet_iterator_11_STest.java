package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

public class CompactSet_iterator_11_STest {

    @Test
    public void testIterator() {
        // Arrange – create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act – obtain an iterator and walk through the elements
        Iterator<String> it = set.iterator();

        // Assert – iterator reports elements correctly
        assertTrue("Iterator should have at least one element", it.hasNext());

        // Grab the first element (order is not guaranteed for a Set)
        String first = it.next();
        assertNotNull("First element returned by iterator must not be null", first);

        // Collect the rest of the elements
        Set<String> iterated = new HashSet<>();
        iterated.add(first);
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Verify that all expected elements were visited
        assertEquals("Iterator should have visited exactly three distinct elements", 3, iterated.size());
        assertTrue("Iterator should have visited 'alpha'", iterated.containsAll(Arrays.asList("alpha", "beta", "gamma")));

        // The iterator should now be exhausted
        assertFalse("Iterator should be exhausted after consuming all elements", it.hasNext());
        try {
            it.next();
            fail("Calling next() on an exhausted iterator must throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes
        }

        // A fresh iterator must start over and yield the same set of elements
        Iterator<String> freshIt = set.iterator();
        Set<String> freshIterated = new HashSet<>();
        while (freshIt.hasNext()) {
            freshIterated.add(freshIt.next());
        }
        assertEquals("A new iterator must produce the same elements as the previous one", iterated, freshIterated);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.HashSet;
import java.util.Set;

public class CompactSet_iterator_11_SUTest {

    @Test
    public void testIterator() {
        // Arrange – create a CompactSet with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act – obtain an iterator and walk through the set
        Iterator<String> it = set.iterator();
        Set<String> iterated = new HashSet<>();

        while (it.hasNext()) {
            String element = it.next();
            assertNotNull("Iterator returned a null element", element);
            iterated.add(element);
        }

        // Assert – the iterator must have visited every element exactly once
        assertEquals("Iterator did not return the same number of elements as the set size",
                     set.size(), iterated.size());
        assertTrue("Iterator missed some elements", iterated.containsAll(set));

        // After exhaustion, hasNext must be false
        assertFalse("hasNext() should be false after the iterator is exhausted", it.hasNext());

        // next() after exhaustion must throw NoSuchElementException
        try {
            it.next();
            fail("Calling next() on an exhausted iterator should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behaviour
        }

        // Verify that remove() works as defined by CompactSet's iterator
        Iterator<String> it2 = set.iterator();
        if (it2.hasNext()) {
            String first = it2.next(); // advance to first element

            // remove the element we just visited
            it2.remove();

            // The set should no longer contain the removed element
            assertFalse("Element should have been removed from the set", set.contains(first));
            // The size should have decreased by one
            assertEquals("Set size should have decreased after remove()", 2, set.size());

            // Calling remove() again without a preceding next() must throw IllegalStateException
            try {
                it2.remove();
                fail("Calling remove() twice without an intervening next() should throw IllegalStateException");
            } catch (IllegalStateException expected) {
                // expected behaviour
            }
        } else {
            fail("Iterator should have at least one element for remove() test");
        }
    }
}

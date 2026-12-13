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

        // Verify that remove() is not supported (CompactSet iterator is read‑only)
        Iterator<String> it2 = set.iterator();
        if (it2.hasNext()) {
            it2.next(); // advance to first element
            try {
                it2.remove();
                fail("Iterator.remove() should throw UnsupportedOperationException");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
        }
    }
}

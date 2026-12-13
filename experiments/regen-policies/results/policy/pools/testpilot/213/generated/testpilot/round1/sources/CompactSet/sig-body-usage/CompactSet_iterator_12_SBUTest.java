package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.HashSet;
import java.util.Set;

public class CompactSet_iterator_12_SBUTest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet and populate it with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("Alpha");
        set.add("Beta");
        set.add("Gamma");

        // Act: obtain the iterator and walk through the elements
        Iterator<String> it = set.iterator();

        // Collect the elements returned by the iterator
        Set<String> iterated = new HashSet<>();
        while (it.hasNext()) {
            String element = it.next();
            // Ensure the iterator never returns null for our test data
            assertNotNull("Iterator returned null element", element);
            iterated.add(element);
        }

        // Assert: the iterator should have visited exactly the elements we added
        assertEquals("Iterator did not return the expected number of elements",
                     3, iterated.size());
        assertTrue("Iterator missed element 'Alpha'", iterated.contains("Alpha"));
        assertTrue("Iterator missed element 'Beta'", iterated.contains("Beta"));
        assertTrue("Iterator missed element 'Gamma'", iterated.contains("Gamma"));

        // Assert: after exhaustion, hasNext() must be false and next() must throw
        assertFalse("hasNext() should be false after full iteration", it.hasNext());
        try {
            it.next();
            fail("Calling next() after iterator is exhausted should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Tests for {@link CompactSet#iterator()}.
 */
public class CompactSet_iterator_4_STest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet and populate it
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act: obtain an iterator and walk through the elements
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();

        while (it.hasNext()) {
            Integer value = it.next();
            iterated.add(value);
            // Remove the element '2' via the iterator's remove method
            if (value.equals(2)) {
                it.remove();
            }
        }

        // Assert: iterator returned all three original elements (order not guaranteed)
        assertThat(iterated, Matchers.containsInAnyOrder(1, 2, 3));

        // The set should now have size 2 and no longer contain the removed element
        assertEquals(2, set.size());
        assertFalse(set.contains(2));
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));

        // The iterator should report no further elements
        assertFalse(it.hasNext());

        // Calling next() when exhausted must throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}

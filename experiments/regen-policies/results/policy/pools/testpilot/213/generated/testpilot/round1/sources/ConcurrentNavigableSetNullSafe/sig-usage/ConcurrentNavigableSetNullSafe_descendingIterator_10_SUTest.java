package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SUTest {

    @Test
    public void testDescendingIterator() {
        // Arrange: create a set that allows nulls and add elements in arbitrary order
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Act: obtain the descending iterator and collect its output
        Iterator<String> it = set.descendingIterator();
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }

        // Assert: the iterator should return null first, then the elements in reverse natural order
        List<String> expected = Arrays.asList(null, "C", "B", "A");
        assertEquals("Descending iterator produced unexpected order", expected, actual);

        // Additional sanity checks
        assertFalse("Iterator should be exhausted after full traversal", it.hasNext());
        // Calling next() on an exhausted iterator should throw NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (java.util.NoSuchElementException ignored) {
            // expected
        }
    }
}

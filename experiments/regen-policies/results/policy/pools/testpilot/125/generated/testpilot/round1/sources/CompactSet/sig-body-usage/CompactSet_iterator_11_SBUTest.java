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

public class CompactSet_iterator_11_SBUTest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Act: obtain an iterator and consume all elements
        Iterator<String> iterator = set.iterator();
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // Assert: the iterator returned exactly the elements that were added (order not guaranteed)
        assertThat(collected, Matchers.containsInAnyOrder("A", "B", "C"));

        // The iterator should now be exhausted
        assertFalse("Iterator should report no more elements", iterator.hasNext());

        // Calling next() on an exhausted iterator must throw NoSuchElementException
        try {
            iterator.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link CompactSet#iterator()}.
 */
public class CompactSet_iterator_12_SUTest {

    @Test
    public void testIterator() {
        // Arrange: create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("A");
        set.add("B");
        set.add("C");

        // Act: obtain an iterator and walk through the elements
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert: the iterator must have returned exactly the three elements added,
        // regardless of order (CompactSet does not guarantee ordering)
        assertThat(iterated, Matchers.containsInAnyOrder("A", "B", "C"));

        // Assert: iterator.remove() should not be supported and must throw
        it = set.iterator(); // get a fresh iterator for this check
        assertTrue("Iterator should have at least one element", it.hasNext());
        it.next(); // advance once
        try {
            it.remove();
            fail("Expected UnsupportedOperationException from iterator.remove()");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class ConcurrentSet_iterator_7_STest {

    @Test
    public void testIterator() {
        // Create a ConcurrentSet and populate it
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Obtain an iterator and collect the elements it returns
        Iterator<Integer> it = set.iterator();
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            Integer val = it.next();
            iterated.add(val);
            // Remove element 2 via iterator's remove()
            if (val == 2) {
                it.remove();
            }
        }

        // Verify that the iterator returned exactly the three elements (order not guaranteed)
        assertThat(iterated, containsInAnyOrder(1, 2, 3));

        // After removal via iterator, the set should no longer contain 2
        assertTrue(set.contains(1));
        assertTrue(set.contains(3));
        assertFalse(set.contains(2));
        assertEquals(2, set.size());

        // Verify that calling next() after exhaustion throws NoSuchElementException
        try {
            it.next();
            fail("Expected NoSuchElementException when calling next() on exhausted iterator");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}

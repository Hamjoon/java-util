package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} implementation of {@link ConcurrentSet}.
 */
public class ConcurrentSet_iterator_7_SBTest {

    @Test
    public void testIterator() {
        // Create a set and populate it with distinct values
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. Verify that the iterator returns all elements (order is not guaranteed)
        Iterator<String> it = set.iterator();
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat("Iterator should return exactly the added elements",
                collected, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 2. Verify that remove() works via the iterator
        Iterator<String> remover = set.iterator();
        while (remover.hasNext()) {
            String value = remover.next();
            if ("beta".equals(value)) {
                remover.remove(); // remove "beta" from the set
            }
        }
        // After removal, the set must no longer contain "beta"
        assertFalse("Set should no longer contain the removed element", set.contains("beta"));
        // The remaining elements must still be present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));

        // 3. Verify that calling remove() before next() throws IllegalStateException
        Iterator<String> illegal = set.iterator();
        try {
            illegal.remove();
            fail("Calling remove() before next() should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected path
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link ConcurrentList}.
 */
public class ConcurrentList_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Empty list should produce "[]"
        ConcurrentList<String> empty = new ConcurrentList<>();
        assertEquals("[]", empty.toString());

        // Populate with a few elements, including a null, and verify format
        empty.add("a");
        empty.add(null);
        empty.add("c");
        assertEquals("[a, null, c]", empty.toString());

        // Remove an element and verify the string reflects the change
        empty.remove(1); // removes the null
        assertEquals("[a, c]", empty.toString());

        // Stress test: concurrently add many elements and ensure toString does not throw
        // and reflects the final size. Order is not guaranteed for concurrent adds,
        // but the string must be a valid list representation containing all elements.
        ConcurrentList<Integer> concurrent = new ConcurrentList<>();

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                concurrent.add(i);
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 1000; i < 2000; i++) {
                concurrent.add(i);
            }
        });

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // Verify size after both threads complete
        assertEquals(2000, concurrent.size());

        // Verify that toString returns a syntactically correct list representation
        String representation = concurrent.toString();
        assertTrue("String should start with '[' and end with ']'", 
                   representation.startsWith("[") && representation.endsWith("]"));

        // Spot‑check that a few known elements appear in the string
        assertThat(representation, Matchers.containsString("0"));
        assertThat(representation, Matchers.containsString("1999"));
    }
}

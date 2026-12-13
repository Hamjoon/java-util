package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@link CaseInsensitiveSet#iterator()} implementation.
 */
public class CaseInsensitiveSet_iterator_6_SBTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with differing case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");
        set.add("one"); // duplicate, different case – should not increase size

        // Verify that the set size reflects case‑insensitive uniqueness.
        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // Obtain an iterator and collect the elements it returns.
        Iterator<String> iterator = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // The iterator must have visited exactly the two stored keys.
        assertEquals("Iterator should have visited exactly two elements", 2, iterated.size());
        // The original case of the first inserted key is preserved.
        assertThat(iterated, Matchers.containsInAnyOrder("One", "Two"));

        // Test the iterator's remove() method – remove the element "Two" (case‑insensitively).
        Iterator<String> remover = set.iterator();
        while (remover.hasNext()) {
            String value = remover.next();
            if (value.equalsIgnoreCase("two")) {
                remover.remove();
            }
        }

        // After removal, the set must no longer contain "Two" and size must be 1.
        assertFalse("Set should no longer contain 'Two' after iterator.remove()", set.contains("Two"));
        assertEquals("Set size should be 1 after removal", 1, set.size());
        // The remaining element must be the one representing "One".
        assertTrue("Remaining element should be 'One' (any case)", set.contains("One"));
    }
}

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
 * Tests the {@code iterator()} method of {@link CaseInsensitiveSet}.
 * The iterator must return the original case of the stored strings
 * and must reflect removals performed through the iterator.
 */
public class CaseInsensitiveSet_iterator_6_SBDTest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        // Adding a duplicate value with different case must not create a new entry.
        set.add("HELLO");

        // Verify the set size reflects case‑insensitive uniqueness.
        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // Collect the elements returned by the iterator.
        Iterator<String> iterator = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (iterator.hasNext()) {
            iterated.add(iterator.next());
        }

        // The iterator must preserve the original case of the first inserted values.
        assertThat("Iterator should contain the original case strings",
                iterated, Matchers.containsInAnyOrder("Hello", "world"));
        assertFalse("Iterator must not contain the duplicate with different case",
                iterated.contains("HELLO"));

        // Test that removal via the iterator updates the underlying set.
        Iterator<String> removalIter = set.iterator();
        while (removalIter.hasNext()) {
            String value = removalIter.next();
            if ("world".equals(value)) {
                removalIter.remove();
            }
        }

        // After removal, the set should no longer contain the removed element.
        assertFalse("Set should no longer contain 'world' after iterator removal", set.contains("world"));
        assertEquals("Set size should be reduced after removal", 1, set.size());
        assertTrue("Remaining element should be 'Hello'", set.contains("Hello"));
    }
}

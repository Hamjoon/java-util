package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_iterator_6_STest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add a mixture of differently‑cased strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("two");
        set.add("THREE");
        set.add("test");
        set.add("TEST"); // duplicate in different case – should not increase size

        // Verify the set size reflects case‑insensitive uniqueness
        // Expected size is 4 because "test" and "TEST" are considered the same element
        assertEquals("Set should contain 4 logical elements (duplicate ignored)", 4, set.size());

        // Obtain an iterator and collect the elements it yields
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // The iterator must have visited exactly the same number of elements as the set size
        assertEquals("Iterator should return exactly the set size elements", set.size(), iterated.size());

        // All expected elements (ignoring case) must be present in the iterator output
        assertThat(iterated, Matchers.containsInAnyOrder("One", "two", "THREE", "test"));

        // Verify that iterator.remove() works – remove the element "two"
        it = set.iterator();
        while (it.hasNext()) {
            String val = it.next();
            if ("two".equalsIgnoreCase(val)) {
                it.remove();
                break;
            }
        }
        // After removal, size should decrease by one and "two" should no longer be present
        assertEquals("Set size should decrease after iterator.remove()", 3, set.size());
        assertFalse("Removed element should no longer be present", set.contains("two"));
        // Ensure other elements are still present
        assertTrue(set.contains("One"));
        assertTrue(set.contains("THREE"));
        assertTrue(set.contains("test"));
    }
}

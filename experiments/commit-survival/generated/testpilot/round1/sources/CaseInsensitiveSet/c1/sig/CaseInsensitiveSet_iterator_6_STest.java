package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the iterator() method of {@link CaseInsensitiveSet}.
 */
public class CaseInsensitiveSet_iterator_6_STest {

    @Test
    public void testIterator() {
        // Create a case‑insensitive set and add a few values with mixed case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("two");
        set.add("THREE");

        // Obtain the iterator and walk through the elements.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();

        while (it.hasNext()) {
            String value = it.next();
            iterated.add(value);

            // Remove the element that equals "two" ignoring case.
            if (value.equalsIgnoreCase("two")) {
                it.remove();
            }
        }

        // After removal the set should contain only the two remaining values.
        assertEquals("Set should contain two elements after removal via iterator", 2, set.size());
        assertFalse("Set should no longer contain \"two\" (any case)", set.contains("two"));
        assertTrue("Set should still contain \"One\" (any case)", set.contains("ONE"));
        assertTrue("Set should still contain \"THREE\" (any case)", set.contains("three"));

        // The iterator must have visited all three original elements (order is not guaranteed).
        assertThat("Iterator should have returned all original elements",
                iterated, Matchers.containsInAnyOrder("One", "two", "THREE"));
    }
}

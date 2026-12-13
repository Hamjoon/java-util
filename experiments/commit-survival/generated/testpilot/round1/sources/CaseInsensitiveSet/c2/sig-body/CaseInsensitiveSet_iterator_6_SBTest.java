package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link CaseInsensitiveSet}.
 * The iterator should reflect the elements that were added (preserving
 * insertion order) and support element removal.
 */
public class CaseInsensitiveSet_iterator_6_SBTest {

    @Test
    public void testIterator() {
        // Arrange: create a case‑insensitive set and add a few values with mixed case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("two");
        set.add("THREE");

        // Act: obtain the iterator and collect the elements it yields.
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }

        // Assert: the iterator should have returned the three elements in insertion order.
        assertEquals("Iterator should return exactly three elements", 3, iterated.size());
        assertEquals("First element should be 'One'", "One", iterated.get(0));
        assertEquals("Second element should be 'two'", "two", iterated.get(1));
        assertEquals("Third element should be 'THREE'", "THREE", iterated.get(2));

        // Act again: use the iterator's remove() to delete an element.
        it = set.iterator();
        while (it.hasNext()) {
            String value = it.next();
            if ("two".equals(value)) {
                it.remove(); // remove the element via iterator
            }
        }

        // Assert: the set should now contain only the remaining two elements,
        // and the removed element should no longer be present (case‑insensitively).
        assertEquals("Set should contain two elements after removal", 2, set.size());
        assertTrue("Set should still contain 'One'", set.contains("ONE"));
        assertTrue("Set should still contain 'THREE'", set.contains("three"));
        assertFalse("Set should no longer contain 'two'", set.contains("TWO"));
    }
}

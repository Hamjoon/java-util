package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@code iterator()} method of {@link ConcurrentSet}.
 */
public class ConcurrentSet_iterator_7_SBTest {

    @Test
    public void testIterator() {
        // Arrange – create a set with a few distinct values, including null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("a");
        set.add("b");
        set.add(null);

        // Act – obtain the iterator and walk through the elements.
        Iterator<String> iterator = set.iterator();
        List<String> seen = new ArrayList<>();

        while (iterator.hasNext()) {
            String value = iterator.next();
            seen.add(value);
            // Remove the element "a" while iterating to test the iterator's remove support.
            if ("a".equals(value)) {
                iterator.remove();
            }
        }

        // Assert – the iterator should have visited all three elements (order is not guaranteed).
        assertThat(seen, Matchers.containsInAnyOrder("a", "b", null));

        // The element "a" must have been removed from the set via the iterator.
        assertFalse("Element 'a' should have been removed", set.contains("a"));
        // The remaining elements must still be present.
        assertTrue("Element 'b' should still be present", set.contains("b"));
        assertTrue("Null element should still be present", set.contains(null));
    }
}

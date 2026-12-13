package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collection;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code values()} view of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_values_22_SBTest {

    @Test
    public void testValues() {
        // Create a concrete instance of the abstract map, supplying a backing ConcurrentMap.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(
                new ConcurrentHashMap<String, String>()) {
            private static final long serialVersionUID = 1L;
        };

        // Populate the map, including a null value.
        map.put("a", "alpha");
        map.put("b", null);
        map.put("c", "gamma");

        // Obtain the values collection.
        Collection<String> values = map.values();

        // Basic size and containment checks (including null).
        assertEquals(3, values.size());
        assertTrue(values.contains("alpha"));
        assertTrue(values.contains(null));
        assertTrue(values.contains("gamma"));
        assertThat(values, Matchers.containsInAnyOrder("alpha", null, "gamma"));

        // Remove an element via the iterator and verify the map reflects the change.
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("alpha".equals(v)) {
                it.remove();
                break;
            }
        }
        assertEquals(2, values.size());
        assertFalse(values.contains("alpha"));
        assertFalse(map.containsKey("a"));

        // Clear the collection and ensure the underlying map is empty.
        values.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, values.size());
    }
}

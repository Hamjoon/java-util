package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code values()} view of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_values_22_SBTest {

    @Test
    public void testValues() {
        // Create a concrete instance of the abstract class, supplying a backing ConcurrentMap.
        AbstractConcurrentNullSafeMap<String, String> map =
                new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<String, String>()) {};

        // Populate the map – include a null value to exercise the null‑masking logic.
        map.put("a", "1");
        map.put("b", null);
        map.put("c", "3");

        // Obtain the live values view.
        Collection<String> values = map.values();

        // 1. Size reflects the number of entries.
        assertEquals("Initial size should be 3", 3, values.size());

        // 2. contains() works for present values (including null) and rejects absent ones.
        assertTrue("Should contain \"1\"", values.contains("1"));
        assertTrue("Should contain null", values.contains(null));
        assertTrue("Should contain \"3\"", values.contains("3"));
        assertFalse("Should not contain \"non\"", values.contains("non"));

        // 3. Iterator returns all values (order is unspecified, so compare as a Set).
        Set<String> expected = new HashSet<>(Arrays.asList("1", null, "3"));
        Set<String> actual = new HashSet<>(values);
        assertEquals("Iterator should expose all values", expected, actual);

        // 4. Removing via the iterator updates both the view and the underlying map.
        Iterator<String> it = values.iterator();
        while (it.hasNext()) {
            String v = it.next();
            if ("1".equals(v)) {
                it.remove();          // remove the entry whose value is "1"
                break;
            }
        }
        assertEquals("Size after iterator.remove() should be 2", 2, values.size());
        assertFalse("Map should no longer contain key \"a\"", map.containsKey("a"));
        assertFalse("Values view should no longer contain \"1\"", values.contains("1"));

        // 5. The view is live – adding a new entry is reflected immediately.
        map.put("d", "4");
        assertEquals("Size after adding a new entry should be 3", 3, values.size());
        assertTrue("Values view should contain the newly added value", values.contains("4"));

        // 6. Clearing via the values view clears the map.
        values.clear();
        assertTrue("Map should be empty after values.clear()", map.isEmpty());
        assertEquals("Values view should be empty after clear", 0, values.size());
    }
}

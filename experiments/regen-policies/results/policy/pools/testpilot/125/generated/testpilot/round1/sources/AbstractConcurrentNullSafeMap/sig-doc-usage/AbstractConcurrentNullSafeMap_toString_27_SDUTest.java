package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toString()} implementation of {@link AbstractConcurrentNullSafeMap}.
 */
public class AbstractConcurrentNullSafeMap_toString_27_SDUTest {

    @Test
    public void testToString() {
        // Use the concrete implementation provided by the library.
        AbstractConcurrentNullSafeMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1. Empty map should produce "{}"
        assertEquals("{}", map.toString());

        // 2. Populate the map with a few entries.
        map.put("a", 1);
        map.put("b", 2);
        map.put("c", 3);

        // 3. Verify the string representation format.
        String result = map.toString();

        // It must start with '{' and end with '}'
        assertTrue("String should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Strip the surrounding braces.
        String inner = result.substring(1, result.length() - 1);

        // Split the inner part on ", " to obtain the individual key=value fragments.
        List<String> fragments = inner.isEmpty()
                ? Collections.emptyList()
                : Arrays.asList(inner.split(", "));

        // Expect exactly three fragments.
        assertEquals("There should be three key=value fragments", 3, fragments.size());

        // The fragments may appear in any order (hash‑map order is not guaranteed),
        // but each must match the expected "key=value" string.
        assertThat(fragments, Matchers.containsInAnyOrder("a=1", "b=2", "c=3"));
    }
}

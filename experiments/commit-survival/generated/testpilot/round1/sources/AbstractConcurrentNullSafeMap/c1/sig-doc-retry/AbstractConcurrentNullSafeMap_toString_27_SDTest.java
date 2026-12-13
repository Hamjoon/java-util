package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_toString_27_SDTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract class via an anonymous subclass.
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            // No additional implementation needed; all abstract behavior is provided by the parent.
        };

        // 1. Verify the string representation of an empty map.
        assertEquals("Empty map should be represented as {}", "{}", map.toString());

        // 2. Add a single entry and verify the format.
        map.put("one", 1);
        assertEquals("Single entry map should be represented as {one=1}", "{one=1}", map.toString());

        // 3. Add a second entry and verify that both entries appear,
        //    separated by a comma and a space.  The order of entries in a
        //    ConcurrentHashMap is not guaranteed, so we accept either ordering.
        map.put("two", 2);
        String result = map.toString();

        // The result must start with '{' and end with '}' and contain both mappings.
        assertTrue("Result should start with '{' and end with '}'", result.startsWith("{") && result.endsWith("}"));

        // Remove the surrounding braces for easier checking.
        String inner = result.substring(1, result.length() - 1);

        // Split on ", " to get the individual key‑value strings.
        String[] parts = inner.split(", ");

        assertEquals("There should be exactly two mappings", 2, parts.length);

        // Verify that the expected mappings are present, regardless of order.
        assertTrue("Mapping 'one=1' must be present",
                parts[0].equals("one=1") || parts[1].equals("one=1"));
        assertTrue("Mapping 'two=2' must be present",
                parts[0].equals("two=2") || parts[1].equals("two=2"));
    }
}

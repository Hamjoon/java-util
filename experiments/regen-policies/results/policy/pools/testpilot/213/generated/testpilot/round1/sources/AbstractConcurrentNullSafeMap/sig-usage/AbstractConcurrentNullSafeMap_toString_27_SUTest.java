package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.ConcurrentNullSafeHashMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_toString_27_SUTest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract class.
        ConcurrentMap<String, Integer> map = new ConcurrentNullSafeHashMap<>();

        // 1. Empty map – toString should be exactly "{}"
        assertEquals("Empty map should render as {}", "{}", map.toString());

        // 2. Populate the map with a few entries.
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // 3. Verify the string representation contains the expected key‑value pairs.
        String s = map.toString();

        // It must start with '{' and end with '}'
        assertThat(s, both(startsWith("{")).and(endsWith("}")));

        // All entries must be present (order is not guaranteed for a concurrent map)
        assertThat(s, allOf(
                containsString("alpha=1"),
                containsString("beta=2"),
                containsString("gamma=3")
        ));

        // 4. Ensure there are exactly three commas (i.e., three entries)
        // Count commas in the string representation.
        long commaCount = s.chars().filter(ch -> ch == ',').count();
        assertEquals("There should be exactly two commas separating three entries", 2L, commaCount);
    }
}

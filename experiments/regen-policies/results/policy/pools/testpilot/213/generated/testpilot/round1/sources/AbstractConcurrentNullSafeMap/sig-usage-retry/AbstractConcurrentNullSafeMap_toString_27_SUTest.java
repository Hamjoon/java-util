package com.cedarsoftware.util;

import org.junit.Test;
import java.util.concurrent.ConcurrentMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractConcurrentNullSafeMap_toString_27_SUTest {

    /**
     * Simple concrete implementation of the abstract class so we can exercise its
     * {@code toString()} implementation without relying on any external concrete
     * class that may not be present in the test class‑path.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        // No additional behaviour – we just inherit the implementation from the
        // abstract base class.  The default constructor of the abstract class is
        // sufficient for the test.
    }

    @Test
    public void testToString() {
        // 1. Create a concrete instance of the abstract class.
        ConcurrentMap<String, Integer> map = new TestMap<>();

        // 2. Empty map – toString should be exactly "{}"
        assertEquals("Empty map should render as {}", "{}", map.toString());

        // 3. Populate the map with a few entries.
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        // 4. Verify the string representation contains the expected key‑value pairs.
        String s = map.toString();

        // It must start with '{' and end with '}'
        assertThat(s, both(startsWith("{")).and(endsWith("}")));

        // All entries must be present (order is not guaranteed for a concurrent map)
        assertThat(s, allOf(
                containsString("alpha=1"),
                containsString("beta=2"),
                containsString("gamma=3")
        ));

        // 5. Ensure there are exactly two commas (i.e., three entries)
        long commaCount = s.chars().filter(ch -> ch == ',').count();
        assertEquals("There should be exactly two commas separating three entries", 2L, commaCount);
    }
}

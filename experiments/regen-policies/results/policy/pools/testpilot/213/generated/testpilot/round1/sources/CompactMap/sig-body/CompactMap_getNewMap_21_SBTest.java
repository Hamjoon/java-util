package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests the protected {@code getNewMap()} method of {@link CompactMap}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactMap_getNewMap_21_SBTest {

    /** Simple subclass that makes the protected method publicly accessible. */
    private static class ExposedCompactMap<K, V> extends CompactMap<K, V> {
        public Map<K, V> exposeGetNewMap() {
            return super.getNewMap();
        }
    }

    @Test
    public void testGetNewMap() {
        ExposedCompactMap<String, Integer> map = new ExposedCompactMap<>();

        // First call – should return a non‑null, empty HashMap instance
        Map<String, Integer> first = map.exposeGetNewMap();
        assertNotNull("First map instance should not be null", first);
        assertTrue("First map should be empty", first.isEmpty());
        assertThat("First map should be a HashMap", first, instanceOf(HashMap.class));

        // Second call – should return a different (new) instance
        Map<String, Integer> second = map.exposeGetNewMap();
        assertNotNull("Second map instance should not be null", second);
        assertTrue("Second map should be empty", second.isEmpty());
        assertThat("Second map should be a HashMap", second, instanceOf(HashMap.class));

        // Verify that the two maps are distinct objects
        assertNotSame("Each call should produce a new map instance", first, second);
    }
}

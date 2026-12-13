package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Test for {@link AbstractConcurrentNullSafeMap#hashCode()}.
 */
public class AbstractConcurrentNullSafeMap_hashCode_26_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that supplies a {@link ConcurrentHashMap} to the superclass constructor.
     * This allows null keys and values, which are needed to fully exercise the
     * {@code hashCode} logic.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {
        public TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    @Test
    public void testHashCode() {
        TestMap map = new TestMap();

        // Populate the map with a mixture of null and non‑null keys/values.
        map.put("a", "alpha");
        map.put(null, "beta");
        map.put("c", null);
        map.put(null, null);

        // Compute the expected hash code according to the implementation contract.
        int expected = 0;
        expected += ("a".hashCode()) ^ ("alpha".hashCode()); // both non‑null
        expected += 0 ^ ("beta".hashCode());                // null key
        expected += ("c".hashCode()) ^ 0;                   // null value
        expected += 0 ^ 0;                                  // both null

        assertEquals("Hash code should match the summed XOR of key/value hashes",
                     expected, map.hashCode());

        // Add another entry and verify that the hash code updates accordingly.
        map.put("d", "delta");
        expected += ("d".hashCode()) ^ ("delta".hashCode());

        assertEquals("Hash code should reflect the added entry",
                     expected, map.hashCode());
    }
}

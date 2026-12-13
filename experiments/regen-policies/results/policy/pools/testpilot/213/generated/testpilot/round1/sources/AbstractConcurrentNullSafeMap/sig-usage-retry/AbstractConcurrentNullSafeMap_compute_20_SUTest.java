package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Test suite for {@link AbstractConcurrentNullSafeMap#compute(Object, java.util.function.BiFunction)}.
 *
 * The original test failed because {@code AbstractConcurrentNullSafeMap} requires a
 * {@code ConcurrentMap} to be supplied to its constructor and does not declare a
 * {@code getDelegate()} method to override.  The fixed version supplies a
 * {@code ConcurrentHashMap} to the superclass constructor and does not attempt to
 * override a non‑existent method.
 */
public class AbstractConcurrentNullSafeMap_compute_20_SUTest {

    @Test
    public void testCompute() {
        // --------------------------------------------------------------------
        // Create a minimal concrete implementation of the abstract class.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map =
                new AbstractConcurrentNullSafeMap<String, Integer>(new ConcurrentHashMap<>()) {
                    // No additional implementation required.
                };

        // --------------------------------------------------------------------
        // 1. Compute on a missing key – the remapping function receives null and
        //    returns a non‑null value, which must be stored and returned.
        // --------------------------------------------------------------------
        Integer r1 = map.compute("alpha", (k, v) -> {
            assertNull("Value for missing key must be null", v);
            return 1;
        });
        assertEquals(Integer.valueOf(1), r1);
        assertEquals(Integer.valueOf(1), map.get("alpha"));

        // --------------------------------------------------------------------
        // 2. Compute on an existing key – the function receives the current value.
        // --------------------------------------------------------------------
        Integer r2 = map.compute("alpha", (k, v) -> {
            assertEquals("alpha", k);
            assertEquals(Integer.valueOf(1), v);
            return v + 1;
        });
        assertEquals(Integer.valueOf(2), r2);
        assertEquals(Integer.valueOf(2), map.get("alpha"));

        // --------------------------------------------------------------------
        // 3. Compute that returns null – the entry must be removed (or never added).
        // --------------------------------------------------------------------
        Integer r3 = map.compute("beta", (k, v) -> null);
        assertNull(r3);
        assertFalse("Key with null result must not be present", map.containsKey("beta"));

        // --------------------------------------------------------------------
        // 4. Null remapping function must throw NPE, as required by Map.compute.
        // --------------------------------------------------------------------
        try {
            map.compute("gamma", null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

public class AbstractConcurrentNullSafeMap_compute_20_SUTest {

    @Test
    public void testCompute() {
        // --------------------------------------------------------------------
        // Create a minimal concrete implementation of the abstract class.
        // --------------------------------------------------------------------
        AbstractConcurrentNullSafeMap<String, Integer> map = new AbstractConcurrentNullSafeMap<String, Integer>() {
            private final ConcurrentHashMap<String, Integer> delegate = new ConcurrentHashMap<>();

            @Override
            protected ConcurrentHashMap<String, Integer> getDelegate() {
                return delegate;
            }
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

package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link AbstractConcurrentNullSafeMap#compute(Object, java.util.function.BiFunction)}.
 */
public class AbstractConcurrentNullSafeMap_compute_20_STest {

    /**
     * A minimal concrete implementation of {@link AbstractConcurrentNullSafeMap}
     * that simply delegates to a {@link ConcurrentHashMap}.  The abstract class
     * only requires us to supply the backing map via {@code getMap()}.
     */
    private static class SimpleMap extends AbstractConcurrentNullSafeMap<String, Integer> {
        private final ConcurrentMap<String, Integer> delegate = new ConcurrentHashMap<>();

        @Override
        protected ConcurrentMap<String, Integer> getMap() {
            return delegate;
        }
    }

    @Test
    public void testCompute() {
        SimpleMap map = new SimpleMap();

        // 1. compute on a missing key – the remapping function should receive null and
        //    the result should be stored in the map.
        Integer result1 = map.compute("missing", (k, v) -> (v == null ? 1 : v + 1));
        assertEquals("Result for missing key should be 1", Integer.valueOf(1), result1);
        assertTrue("Map must now contain the key 'missing'", map.containsKey("missing"));
        assertEquals(Integer.valueOf(1), map.get("missing"));

        // 2. compute on an existing key – the function receives the current value.
        map.put("present", 10);
        Integer result2 = map.compute("present", (k, v) -> v + 5);
        assertEquals("Result for existing key should be 15", Integer.valueOf(15), result2);
        assertEquals(Integer.valueOf(15), map.get("present"));

        // 3. compute returning null must remove the entry.
        Integer result3 = map.compute("present", (k, v) -> null);
        assertNull("Result when remapping function returns null must be null", result3);
        assertFalse("Key must be removed after returning null", map.containsKey("present"));

        // 4. compute with a null key should throw NPE (the implementation is null‑safe for values only).
        try {
            map.compute(null, (k, v) -> 0);
            fail("Expected NullPointerException for null key");
        } catch (NullPointerException ignored) {
            // expected
        }

        // 5. compute where the remapping function itself throws – the exception must propagate.
        RuntimeException boom = new RuntimeException("boom");
        try {
            map.compute("error", (k, v) -> { throw boom; });
            fail("Expected RuntimeException from remapping function");
        } catch (RuntimeException e) {
            assertSame("Exception should be the one thrown by the remapping function", boom, e);
        }
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiFunction;

/**
 * Test the {@code compute} method of {@link AbstractConcurrentNullSafeMap}.
 * <p>
 * The original test failed because {@code AbstractConcurrentNullSafeMap} does not have a no‑arg
 * constructor and its internal map field is {@code final}.  The fix creates an anonymous
 * concrete subclass that invokes the protected constructor accepting a {@code ConcurrentMap}
 * instance.  No attempt is made to reassign the {@code internalMap} field.
 */
public class AbstractConcurrentNullSafeMap_compute_20_SBTest {

    @Test
    public void testCompute() {
        // Create a concrete instance of the abstract class using a ConcurrentHashMap as the backing store.
        AbstractConcurrentNullSafeMap<String, String> map = new AbstractConcurrentNullSafeMap<String, String>(new ConcurrentHashMap<>()) {
            // No additional implementation required.
        };

        // 1. compute on an existing key – the remapping function should receive the unmasked key and old value.
        map.put("a", "old");
        String resultA = map.compute("a", (k, v) -> {
            assertEquals("a", k);          // key must be unmasked
            assertEquals("old", v);       // old value must be unmasked
            return v + "X";
        });
        assertEquals("oldX", resultA);
        assertEquals("oldX", map.get("a"));

        // 2. compute on a missing key – old value is null, function can create a new mapping.
        String resultB = map.compute("b", (k, v) -> {
            assertEquals("b", k);
            assertNull(v);
            return "new";
        });
        assertEquals("new", resultB);
        assertEquals("new", map.get("b"));

        // 3. compute that returns null – the entry must be removed.
        String resultRemove = map.compute("a", (k, v) -> {
            assertEquals("a", k);
            assertEquals("oldX", v);
            return null; // signal removal
        });
        assertNull(resultRemove);
        assertNull(map.get("a"));
        // ensure other entries are untouched
        assertEquals("new", map.get("b"));

        // 4. compute with a null key – the map must treat null specially but still expose it as null to the function.
        String resultNullKey = map.compute(null, (k, v) -> {
            assertNull(k);          // key presented to the function is null
            assertNull(v);          // no previous value
            return "nullKey";
        });
        assertEquals("nullKey", resultNullKey);
        assertEquals("nullKey", map.get(null));

        // 5. compute on the null key again, returning null to remove it.
        String resultNullKeyRemove = map.compute(null, (k, v) -> {
            assertNull(k);
            assertEquals("nullKey", v);
            return null;
        });
        assertNull(resultNullKeyRemove);
        assertNull(map.get(null));
    }
}

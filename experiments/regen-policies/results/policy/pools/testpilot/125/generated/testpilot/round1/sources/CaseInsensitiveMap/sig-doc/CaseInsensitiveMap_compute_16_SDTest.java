package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests for {@link CaseInsensitiveMap#compute(Object, java.util.function.BiFunction)}.
 */
public class CaseInsensitiveMap_compute_16_SDTest {

    @Test
    public void testCompute() {
        // Prepare a case‑insensitive map with an initial entry.
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);

        // Capture the arguments that the remapping function receives.
        AtomicReference<Object> capturedKey = new AtomicReference<>();
        AtomicReference<Object> capturedOldValue = new AtomicReference<>();

        BiFunction<String, Integer, Integer> remapper = (k, v) -> {
            capturedKey.set(k);
            capturedOldValue.set(v);
            // If the old value is null we treat it as a fresh entry (return 10),
            // otherwise we add 5 to the existing value.
            return (v == null) ? 10 : v + 5;
        };

        // 1️⃣ Compute with a key that differs only in case.
        Integer newValue = map.compute("keyone", remapper);
        assertEquals(Integer.valueOf(6), newValue);                     // 1 + 5
        assertEquals(Integer.valueOf(6), map.get("KEYONE"));            // any case works
        assertEquals("keyone", capturedKey.get());                      // original key passed unchanged
        assertEquals(Integer.valueOf(1), capturedOldValue.get());       // old value was 1

        // Reset captures for the next scenario.
        capturedKey.set(null);
        capturedOldValue.set(null);

        // 2️⃣ Compute with a completely new key (absent from the map).
        Integer addedValue = map.compute("NewKey", remapper);
        assertEquals(Integer.valueOf(10), addedValue);                  // null old value → 10
        assertEquals(Integer.valueOf(10), map.get("newkey"));           // stored case‑insensitively
        assertEquals("NewKey", capturedKey.get());                      // key argument is the one supplied
        assertNull(capturedOldValue.get());                             // old value was null

        // 3️⃣ Verify that a null remapping function triggers NPE as per Map contract.
        try {
            map.compute("anyKey", null);
            fail("Expected NullPointerException when remappingFunction is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}

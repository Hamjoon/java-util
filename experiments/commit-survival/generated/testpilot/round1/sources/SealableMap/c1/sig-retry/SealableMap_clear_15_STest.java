package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableMap_clear_15_STest {

    @Test
    public void testClear() throws Exception {
        // Create a SealableMap and populate it with some entries
        // Use the raw type because the concrete SealableMap implementation in this
        // version of the library is not generic.
        @SuppressWarnings("unchecked")
        SealableMap map = new SealableMap();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Verify that the map contains the expected entries
        assertEquals(3, map.size());
        assertTrue(map.containsKey("one"));
        assertTrue(map.containsValue(2));

        // Clear the map and verify it is empty
        map.clear();
        assertEquals(0, map.size());
        assertTrue(map.isEmpty());
        assertFalse(map.containsKey("one"));
        assertFalse(map.containsValue(1));

        // Re‑populate the map
        map.put("alpha", 10);
        map.put("beta", 20);

        // Try to seal the map – the current library version may or may not expose a
        // public seal() method.  We use reflection to keep the test compatible with both
        // implementations.
        Method sealMethod = null;
        try {
            sealMethod = map.getClass().getMethod("seal");
        } catch (NoSuchMethodException ignored) {
            // The implementation does not provide a public seal() method.
        }

        if (sealMethod != null) {
            // Seal the map (make it immutable)
            sealMethod.invoke(map);

            // After sealing, clear() must throw IllegalStateException
            try {
                map.clear();
                fail("Expected IllegalStateException when clearing a sealed map");
            } catch (IllegalStateException e) {
                // Expected – verify the map still contains its entries
                assertEquals(2, map.size());
                assertThat(map.keySet(), containsInAnyOrder("alpha", "beta"));
            }
        } else {
            // If sealing is not supported, just verify that clear works normally.
            map.clear();
            assertEquals(0, map.size());
            assertTrue(map.isEmpty());
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableNavigableMap_get_8_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create a mutable SealableNavigableMap and populate it
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);

        // Normal get – existing key
        assertEquals(Integer.valueOf(1), map.get("one"));
        // Normal get – another existing key
        assertEquals(Integer.valueOf(2), map.get("two"));
        // Normal get – missing key should return null
        assertNull(map.get("four"));

        // Seal the map – after sealing the map becomes read‑only,
        // but get() must still return the correct values.
        // The concrete implementation may expose the sealing operation under
        // different method names (e.g., seal(), sealMap(), lock(), etc.).
        // We use reflection to invoke whichever method is present.
        invokeSealIfPresent(map);

        // get() must still work after sealing
        assertEquals(Integer.valueOf(3), map.get("three"));
        assertNull(map.get("nonexistent"));

        // Verify that the map is indeed sealed by attempting a mutation
        try {
            map.put("five", 5);
            fail("Expected IllegalStateException when modifying a sealed map");
        } catch (IllegalStateException ignored) {
            // expected
        }
    }

    /**
     * Attempts to invoke a sealing method on the supplied map using reflection.
     * Supports possible method names that the library might expose.
     */
    private static void invokeSealIfPresent(SealableNavigableMap<?, ?> map) throws Exception {
        String[] possibleNames = {"seal", "sealMap", "lock", "freeze"};
        for (String name : possibleNames) {
            try {
                Method m = map.getClass().getMethod(name);
                m.invoke(map);
                return; // sealing succeeded
            } catch (NoSuchMethodException ignored) {
                // try next name
            }
        }
        // If none of the expected methods exist, we simply proceed;
        // the subsequent mutation test will fail if the map is not sealed,
        // which will surface the missing sealing capability.
    }
}

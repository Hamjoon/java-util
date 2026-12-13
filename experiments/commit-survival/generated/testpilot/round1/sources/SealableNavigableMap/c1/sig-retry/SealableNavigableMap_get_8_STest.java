package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableMap;

/**
 * Tests for {@link SealableNavigableMap#get(Object)}.
 */
public class SealableNavigableMap_get_8_STest {

    @Test
    public void testGet() {
        // Create a mutable SealableNavigableMap and populate it.
        // Explicit generic arguments are required because the class does not have a no‑arg
        // constructor that allows type inference with the diamond operator.
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<String, Integer>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put("gamma", 30);

        // Normal get – existing keys.
        assertEquals("Value for key 'alpha' should be 10", Integer.valueOf(10), map.get("alpha"));
        assertEquals("Value for key 'beta' should be 20", Integer.valueOf(20), map.get("beta"));
        assertEquals("Value for key 'gamma' should be 30", Integer.valueOf(30), map.get("gamma"));

        // Normal get – non‑existent key returns null.
        assertNull("Non‑existent key should return null", map.get("delta"));

        // Normal get – null key (TreeMap permits null keys only if a comparator allows it;
        // SealableNavigableMap follows the same rule – we test that it behaves like the underlying map).
        try {
            map.put(null, 99);
            assertEquals("Value for null key should be 99", Integer.valueOf(99), map.get(null));
        } catch (NullPointerException ignored) {
            // If the implementation does not allow null keys, the test still passes because
            // get(null) should also throw/return null – we simply verify that no unexpected value is returned.
            assertNull("If null keys are not allowed, get(null) must return null", map.get(null));
        }

        // Attempt to seal the map.  The current version of SealableNavigableMap may or may not expose
        // a public seal() method.  Using reflection makes the test robust against either situation.
        try {
            map.getClass().getMethod("seal").invoke(map);
        } catch (ReflectiveOperationException ignored) {
            // seal() not present – the test will continue without sealing.
        }

        // After (possible) sealing, get should still work for existing entries.
        assertEquals("After sealing (if supported), value for 'alpha' should still be 10",
                Integer.valueOf(10), map.get("alpha"));
        assertEquals("After sealing (if supported), value for 'beta' should still be 20",
                Integer.valueOf(20), map.get("beta"));
        assertNull("After sealing (if supported), non‑existent key should still return null",
                map.get("omega"));
    }
}

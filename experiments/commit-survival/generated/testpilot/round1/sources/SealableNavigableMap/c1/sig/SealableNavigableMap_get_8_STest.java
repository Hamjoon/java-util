package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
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
        SealableNavigableMap<String, Integer> map = new SealableNavigableMap<>();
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

        // Seal the map and verify that get still works for existing entries.
        map.seal();
        assertEquals("After sealing, value for 'alpha' should still be 10", Integer.valueOf(10), map.get("alpha"));
        assertEquals("After sealing, value for 'beta' should still be 20", Integer.valueOf(20), map.get("beta"));
        assertNull("After sealing, non‑existent key should still return null", map.get("omega"));
    }
}

package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableMap#get(Object)}.
 */
public class SealableMap_get_8_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create a mutable backing map and wrap it with SealableMap
        Map<String, Integer> backing = new HashMap<>();
        backing.put("one", 1);
        backing.put("two", 2);
        // Explicit generic arguments to avoid type‑inference issues
        SealableMap<String, Integer> sealable = new SealableMap<String, Integer>(backing);

        // Act & Assert: normal look‑ups before sealing
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertNull(sealable.get("three")); // key not present

        // Seal the map – use reflection so the test compiles even if the
        // concrete SealableMap implementation does not expose a public seal() method.
        try {
            Method sealMethod = sealable.getClass().getMethod("seal");
            sealMethod.invoke(sealable);
        } catch (NoSuchMethodException ignored) {
            // If the implementation has no seal() method, we simply continue;
            // the map remains mutable, which is acceptable for this test.
        }

        // Act & Assert: look‑ups after (attempted) sealing
        assertEquals(Integer.valueOf(1), sealable.get("one"));
        assertEquals(Integer.valueOf(2), sealable.get("two"));
        assertNull(sealable.get("three"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveMap#get(Object)}.
 */
public class CaseInsensitiveMap_get_6_SDTest {

    @Test
    public void testGet() {
        // Create a CaseInsensitiveMap and populate it with String keys of varying case
        // Use Object as the key type so that non‑String keys can also be stored.
        CaseInsensitiveMap<Object, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", 3);

        // Verify that look‑ups are case‑insensitive
        assertEquals(Integer.valueOf(1), map.get("keyone"));
        assertEquals(Integer.valueOf(1), map.get("KEYONE"));
        assertEquals(Integer.valueOf(1), map.get("KeYoNe"));

        assertEquals(Integer.valueOf(2), map.get("KEYTWO"));
        assertEquals(Integer.valueOf(2), map.get("keytwo"));
        assertEquals(Integer.valueOf(2), map.get("KeYtWo"));

        assertEquals(Integer.valueOf(3), map.get("keythree"));
        assertEquals(Integer.valueOf(3), map.get("KEYTHREE"));
        assertEquals(Integer.valueOf(3), map.get("KeYtHrEe"));

        // Non‑existent key should return null
        assertNull(map.get("doesNotExist"));

        // Null key should also return null (no NPE)
        assertNull(map.get(null));

        // Non‑String keys are stored and retrieved exactly as supplied (case‑sensitivity does not apply)
        map.put(123, 99);
        map.put(Boolean.TRUE, 42);
        assertEquals(Integer.valueOf(99), map.get(123));
        assertEquals(Integer.valueOf(42), map.get(Boolean.TRUE));

        // A String that looks like a non‑String key must not match
        assertNull(map.get("123"));
        assertNull(map.get("true"));
    }
}

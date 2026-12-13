package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CaseInsensitiveMap#get(Object)}.
 */
public class CaseInsensitiveMap_get_2_STest {

    @Test
    public void testGet() {
        // Arrange: create a case‑insensitive map and populate it with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Act & Assert: retrieving with different capitalisations should return the same values
        assertEquals("value1", map.get("keyone"));
        assertEquals("value1", map.get("KEYONE"));
        assertEquals("value2", map.get("keytwo"));
        assertEquals("value2", map.get("KeyTwo"));
        assertEquals("value3", map.get("KEYTHREE"));
        assertEquals("value3", map.get("KeyThree"));

        // Act & Assert: a key that does not exist should return null
        assertNull(map.get("nonexistent"));

        // Act & Assert: passing a null key should also return null (no NPE)
        assertNull(map.get(null));

        // Act & Assert: a key of a different type (e.g., Integer) should not match any String key
        assertNull(map.get(123));

        // Additional sanity check: the map size remains unchanged
        assertThat(map.size(), Matchers.is(3));
    }
}

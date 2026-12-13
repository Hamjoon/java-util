package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveMap_clear_13_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a case‑insensitive map and populate it
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // Pre‑condition checks
        assertEquals(2, map.size());
        assertTrue(map.containsKey("keyone"));
        assertTrue(map.containsKey("keytwo"));
        assertEquals("value1", map.get("KEYONE"));
        assertEquals("value2", map.get("keytwo"));

        // Act: clear the map
        map.clear();

        // Assert: map is empty and behaves as such
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertFalse(map.containsKey("keyone"));
        assertNull(map.get("KEYONE"));
        assertThat(map.keySet(), Matchers.empty());
        assertThat(map.values(), Matchers.empty());
    }
}

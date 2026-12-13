package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_get_6_STest {

    @Test
    public void testGet() {
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // Retrieval should be case‑insensitive
        assertEquals("value1", map.get("keyone"));
        assertEquals("value2", map.get("keytwo"));
        assertEquals("value2", map.get("KeYtWo"));

        // Missing key returns null
        assertNull(map.get("missing"));

        // Non‑String key should safely return null (no exception)
        assertNull(map.get(123));

        // Null key returns null
        assertNull(map.get(null));
    }
}

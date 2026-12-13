package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableMap#get(Object)}.
 */
public class SealableMap_get_8_STest {

    @Test
    public void testGet() {
        // Create a SealableMap and populate it
        SealableMap<String, Integer> map = new SealableMap<String, Integer>();
        map.put("one", 1);
        map.put("two", 2);
        map.put("nullValue", null);

        // Normal get operation before any sealing (if sealing is supported)
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertNull(map.get("missingKey"));
        assertNull(map.get("nullValue"));

        // If the implementation provides a seal operation, it would be called here.
        // The current version of SealableMap does not expose a seal() method,
        // so we simply continue testing read‑only behavior.

        // Verify that get works with a key that is present but has a null value
        // (no further modifications are attempted after this point).
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(2), map.get("two"));
        assertNull(map.get("missingKey"));
        assertNull(map.get("nullValue"));
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.AbstractConcurrentNullSafeMap;
import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractConcurrentNullSafeMap_get_9_SBUTest {

    @Test
    public void testGet() {
        // Use a concrete implementation of AbstractConcurrentNullSafeMap
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();

        // 1. Normal key/value round‑trip
        map.put("Key", "Value");
        assertEquals("Value", map.get("Key"));
        // also verify that a different case still works (case‑insensitive map feature)
        assertEquals("Value", map.get("kEy"));

        // 2. Null key handling – the abstract class masks null keys internally,
        //    so a null key should be stored and retrieved correctly.
        map.put(null, "NullKeyValue");
        assertEquals("NullKeyValue", map.get(null));

        // 3. Null value handling – a key associated with a null value must be
        //    returned as null without throwing an exception.
        map.put("NullValue", null);
        assertNull(map.get("NullValue"));

        // 4. Missing key – should also return null (standard Map contract)
        assertNull(map.get("MissingKey"));
    }
}

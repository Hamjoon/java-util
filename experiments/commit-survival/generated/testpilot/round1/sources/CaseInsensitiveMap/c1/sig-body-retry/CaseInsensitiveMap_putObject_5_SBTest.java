package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import com.cedarsoftware.util.CaseInsensitiveString;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_putObject_5_SBTest {

    @Test
    public void testPutObject() {
        // Create a fresh map
        CaseInsensitiveMap<Object, Object> map = new CaseInsensitiveMap<>();

        // 1. Put a String key – should be wrapped as CaseInsensitiveString
        Object previous = map.putObject("TeStKey", "firstValue");
        assertNull("First insertion should return null", previous);

        // Retrieval must be case‑insensitive
        assertEquals("firstValue", map.get("testkey"));
        assertEquals("firstValue", map.get("TESTKEY"));
        assertEquals("firstValue", map.get("TeStKeY"));

        // The actual stored key should be a CaseInsensitiveString instance
        assertTrue("Stored key should be a CaseInsensitiveString",
                map.keySet().iterator().next() instanceof CaseInsensitiveString);

        // 2. Replace the same logical key with a new value – should return the old value
        Object old = map.putObject("TESTKEY", "secondValue");
        assertEquals("Replacing existing key should return previous value", "firstValue", old);
        assertEquals("secondValue", map.get("testkey"));

        // 3. Put a non‑String key – should be stored unchanged
        Integer intKey = 42;
        Object prevInt = map.putObject(intKey, "intValue");
        assertNull("First insertion of non‑String key should return null", prevInt);
        assertEquals("intValue", map.get(42));

        // Verify that the non‑String key is not wrapped
        boolean foundIntegerKey = false;
        for (Object k : map.keySet()) {
            if (k instanceof Integer && ((Integer) k).intValue() == 42) {
                foundIntegerKey = true;
                break;
            }
        }
        assertTrue("Map should contain the raw Integer key", foundIntegerKey);
    }
}

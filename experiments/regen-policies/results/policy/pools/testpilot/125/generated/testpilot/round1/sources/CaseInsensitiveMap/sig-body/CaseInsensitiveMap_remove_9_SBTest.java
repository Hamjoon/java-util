package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_remove_9_SBTest {

    @Test
    public void testRemove() {
        // Create a CaseInsensitiveMap and populate it with both String and non‑String keys
        CaseInsensitiveMap<Object> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        Integer intKey = 42;
        map.put(intKey, "intValue");

        // Remove a String key using a different case – should succeed and be case‑insensitive
        Object removedString = map.remove("kEyOnE");
        assertEquals("value1", removedString);
        // The key must be absent regardless of case
        assertFalse(map.containsKey("KEYONE"));
        assertFalse(map.containsKey("keyone"));
        // The other String entry must still be present
        assertTrue(map.containsKey("keytwo"));
        assertEquals("value2", map.get("keytwo"));

        // Remove a non‑String key – should behave like a normal map
        Object removedInt = map.remove(intKey);
        assertEquals("intValue", removedInt);

        // After removals only one entry should remain
        assertEquals(1, map.size());
        assertTrue(map.containsKey("KEYTWO"));

        // Removing a key that does not exist must return null
        assertNull(map.remove("nonexistent"));
    }
}

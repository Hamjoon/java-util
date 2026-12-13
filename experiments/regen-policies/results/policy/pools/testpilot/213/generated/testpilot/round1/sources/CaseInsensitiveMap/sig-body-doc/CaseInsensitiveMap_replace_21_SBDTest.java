package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_replace_21_SBDTest {

    @Test
    public void testReplace() {
        // Create a CaseInsensitiveMap and populate it with a key in mixed case
        CaseInsensitiveMap<String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");
        map.put("keyThree", "value3");

        // Verify initial size
        assertEquals(3, map.size());

        // Replace using a different case for an existing key
        String oldValue = map.replace("keyone", "newValue1");
        // The replace method should return the previous value
        assertEquals("value1", oldValue);
        // The new value should be stored and retrievable with any case
        assertEquals("newValue1", map.get("KEYONE"));
        assertEquals("newValue1", map.get("KeyOne"));
        // Size must remain unchanged
        assertEquals(3, map.size());

        // Replace another key using a different case
        oldValue = map.replace("keytwo", "newValue2");
        assertEquals("value2", oldValue);
        assertEquals("newValue2", map.get("keytwo"));
        assertEquals("newValue2", map.get("KeYtWo"));
        assertEquals(3, map.size());

        // Attempt to replace a non‑existent key; should return null and not add the entry
        oldValue = map.replace("nonexistent", "someValue");
        assertNull(oldValue);
        assertFalse(map.containsKey("nonexistent"));
        assertEquals(3, map.size());

        // Ensure that other entries are untouched
        assertEquals("value3", map.get("KEYTHREE"));
    }
}

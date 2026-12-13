package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_remove_19_SUTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with case‑insensitive keys and known values
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", 1);
        map.put("keyTwo", 2);
        map.put("KEYTHREE", null); // also test a null value entry
        assertEquals("pre‑condition: map should contain three entries", 3, map.size());

        // Act & Assert: successful conditional removal (key case differs, value matches)
        boolean removed = map.remove("kEyOnE", 1);
        assertTrue("remove should return true when key (ignoring case) maps to the supplied value", removed);
        assertFalse("key should no longer be present after successful removal", map.containsKey("KeyOne"));
        assertEquals("size should decrease after successful removal", 2, map.size());

        // Act & Assert: removal fails when value does not match
        boolean notRemoved = map.remove("KEYTWO", 99);
        assertFalse("remove should return false when the supplied value does not match the stored value", notRemoved);
        assertTrue("key should still be present after failed removal", map.containsKey("keyTwo"));
        assertEquals("size must remain unchanged after failed removal", 2, map.size());

        // Act & Assert: removal fails when key is absent
        boolean absentKey = map.remove("nonexistent", 0);
        assertFalse("remove should return false when the key is not present", absentKey);
        assertEquals("size must remain unchanged when key is absent", 2, map.size());

        // Act & Assert: successful removal of an entry whose value is null
        boolean nullValueRemoved = map.remove("keythree", null);
        assertTrue("remove should succeed when the stored value is null and null is supplied", nullValueRemoved);
        assertFalse("key with null value should be removed", map.containsKey("KEYTHREE"));
        assertEquals("final size should be 1", 1, map.size());
    }
}

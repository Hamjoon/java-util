package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class CaseInsensitiveMap_putAll_6_STest {

    @Test
    public void testPutAll() {
        // Arrange: create a CaseInsensitiveMap with some initial entries
        CaseInsensitiveMap<String, String> ciMap = new CaseInsensitiveMap<>();
        ciMap.put("KeyOne", "value1");
        ciMap.put("keyTwo", "value2");

        // Act: prepare another map with overlapping and new keys (different cases)
        Map<String, String> other = new HashMap<>();
        other.put("KEYONE", "newValue1");   // same logical key as "KeyOne"
        other.put("keythree", "value3");    // a brand‑new key

        ciMap.putAll(other);

        // Assert: values are correctly merged respecting case‑insensitivity
        assertEquals("newValue1", ciMap.get("keyone"));   // overwritten
        assertEquals("value2", ciMap.get("KEYTWO"));      // unchanged
        assertEquals("value3", ciMap.get("KeyThree"));    // newly added
        assertEquals(3, ciMap.size());

        // Additional check: putAll(null) should not modify the map (the implementation
        // does not throw NullPointerException, it simply ignores a null argument).
        // Verify that the map remains unchanged after the call.
        ciMap.putAll(null);
        assertEquals(3, ciMap.size());
        assertEquals("newValue1", ciMap.get("keyone"));
        assertEquals("value2", ciMap.get("keytwo"));
        assertEquals("value3", ciMap.get("keythree"));
    }
}

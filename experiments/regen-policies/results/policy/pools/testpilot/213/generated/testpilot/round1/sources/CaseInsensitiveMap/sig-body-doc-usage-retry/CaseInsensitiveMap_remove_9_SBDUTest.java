package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveMap_remove_9_SBDUTest {

    @Test
    public void testRemove() {
        // Arrange: create a map with mixed‑case keys
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");
        map.put("KEYTWO", "value2");

        // Act: remove using a different case than the original key
        String removedValue = map.remove("keyone");

        // Assert: the correct value is returned and the entry is gone (case‑insensitively)
        assertEquals("value1", removedValue);
        assertFalse(map.containsKey("KeyOne"));
        assertFalse(map.containsKey("keyone"));
        assertFalse(map.containsKey("KEYONE"));

        // Act & Assert: removing a non‑existent key returns null
        assertNull(map.remove("nonexistent"));

        // Act: remove the second entry using another case variation
        String removedValue2 = map.remove("keytwo");

        // Assert: correct value returned and map is now empty
        assertEquals("value2", removedValue2);
        assertTrue(map.isEmpty());
    }
}

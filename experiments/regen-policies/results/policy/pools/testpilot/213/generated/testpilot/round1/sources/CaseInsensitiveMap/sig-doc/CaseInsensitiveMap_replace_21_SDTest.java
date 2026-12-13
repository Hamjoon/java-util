package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CaseInsensitiveMap_replace_21_SDTest {

    @Test
    public void testReplace() {
        // Arrange: create a case‑insensitive map and add an entry
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("KeyOne", "value1");

        // Act: replace the value using a key with different case
        String previous = map.replace("keyone", "newValue");

        // Assert: the method returns the old value
        assertEquals("value1", previous);
        // The new value is stored and can be retrieved with any case variation
        assertEquals("newValue", map.get("KEYONE"));
        assertEquals("newValue", map.get("KeyOne"));
        assertEquals("newValue", map.get("keyone"));

        // Act: attempt to replace a non‑existent key
        String missingPrev = map.replace("doesNotExist", "something");

        // Assert: replace returns null and the map is unchanged
        assertNull(missingPrev);
        assertEquals(1, map.size());
        assertTrue(map.containsKey("keyone"));
        assertEquals("newValue", map.get("keyone"));
    }
}

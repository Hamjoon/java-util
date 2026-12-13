package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_equals_10_STest {

    @Test
    public void testEquals() {
        // Create two maps with identical entries but different key capitalisation
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", "value");
        map1.put("Another", "second");

        CaseInsensitiveMap<String, String> map2 = new CaseInsensitiveMap<>();
        map2.put("key", "value");
        map2.put("another", "second");

        // The maps should be considered equal because the implementation is case‑insensitive
        assertTrue("Maps with same entries but different key case should be equal", map1.equals(map2));
        assertTrue("Equality should be symmetric", map2.equals(map1));

        // Equality must return false for null
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Equality must return false for an object of a different type
        assertFalse("Map should not be equal to an unrelated object", map1.equals("some string"));

        // Changing a value should break equality
        map2.put("key", "different");
        assertFalse("Maps with different values should not be equal", map1.equals(map2));
    }
}

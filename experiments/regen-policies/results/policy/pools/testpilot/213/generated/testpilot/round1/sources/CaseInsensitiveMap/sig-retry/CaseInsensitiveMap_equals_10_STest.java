package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CaseInsensitiveMap_equals_10_STest {

    @Test
    public void testEquals() {
        // Create two CaseInsensitiveMap instances with the same logical entries but different key capitalisation
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 1);
        map1.put("Another", 2);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 1);          // lower‑case key
        map2.put("ANOTHER", 2);      // upper‑case key

        // They should be equal to each other (both directions)
        assertTrue("Maps with case‑insensitive matching keys should be equal", map1.equals(map2));
        assertTrue("Symmetric equality should hold", map2.equals(map1));

        // Equality must also respect values – change a value and equality should fail
        map2.put("another", 99);
        assertFalse("Maps with different values must not be equal", map1.equals(map2));

        // Reset the value and verify again
        map2.put("another", 2);
        assertTrue("After restoring the value, maps should be equal again", map1.equals(map2));

        // A regular HashMap with the same entries (case‑sensitive) *is* considered equal by
        // CaseInsensitiveMap because its equals implementation performs a case‑insensitive lookup.
        // Therefore the test must expect true, not false.
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("Key", 1);
        hashMap.put("Another", 2);
        assertTrue("CaseInsensitiveMap should be equal to a plain HashMap with the same entries",
                map1.equals(hashMap));

        // Equality must handle null and unrelated types gracefully
        assertFalse("Map should not be equal to null", map1.equals(null));
        assertFalse("Map should not be equal to an object of a different type", map1.equals("some string"));
    }
}

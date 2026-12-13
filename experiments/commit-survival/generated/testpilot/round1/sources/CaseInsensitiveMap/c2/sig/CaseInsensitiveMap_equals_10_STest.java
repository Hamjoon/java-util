package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

public class CaseInsensitiveMap_equals_10_STest {

    @Test
    public void testEquals() {
        // Create two CaseInsensitiveMap instances with the same logical entries but different key capitalisation
        CaseInsensitiveMap<String, String> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", "value1");
        map1.put("Another", "value2");

        CaseInsensitiveMap<String, String> map2 = new CaseInsensitiveMap<>();
        map2.put("key", "value1");          // lower‑case key
        map2.put("ANOTHER", "value2");      // upper‑case key

        // Reflexive: an object must equal itself
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // Symmetric and case‑insensitive equality
        assertTrue("Maps with same entries ignoring case should be equal (map1 vs map2)", map1.equals(map2));
        assertTrue("Maps with same entries ignoring case should be equal (map2 vs map1)", map2.equals(map1));

        // Comparison with null must return false
        assertFalse("Map should not be equal to null", map1.equals(null));

        // Comparison with a different concrete Map implementation should return false
        Map<String, String> hashMap = new HashMap<>();
        hashMap.put("Key", "value1");
        hashMap.put("Another", "value2");
        assertFalse("CaseInsensitiveMap should not be equal to a plain HashMap with same entries", map1.equals(hashMap));

        // Maps with different values for the same keys must not be equal
        CaseInsensitiveMap<String, String> map3 = new CaseInsensitiveMap<>();
        map3.put("Key", "different");
        map3.put("Another", "value2");
        assertFalse("Maps with differing values should not be equal", map1.equals(map3));
    }
}

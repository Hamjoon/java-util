package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_equals_10_SDUTest {

    @Test
    public void testEquals() {
        // map with mixed‑case keys
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 1);
        map1.put("Another", 2);

        // same logical entries, different key case
        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 1);
        map2.put("ANOTHER", 2);

        // reflexive
        assertTrue("Map should be equal to itself", map1.equals(map1));

        // symmetric & case‑insensitive key handling
        assertTrue("Maps with same entries but different key case must be equal", map1.equals(map2));
        assertTrue("Symmetry of equals", map2.equals(map1));

        // different value for an existing key
        CaseInsensitiveMap<String, Integer> map3 = new CaseInsensitiveMap<>();
        map3.put("key", 99);
        map3.put("another", 2);
        assertFalse("Maps differing by value must not be equal", map1.equals(map3));

        // different key altogether
        CaseInsensitiveMap<String, Integer> map4 = new CaseInsensitiveMap<>();
        map4.put("different", 1);
        map4.put("another", 2);
        assertFalse("Maps with different keys must not be equal", map1.equals(map4));

        // null comparison
        assertFalse("Map must not be equal to null", map1.equals(null));

        // comparison with a non‑Map object
        assertFalse("Map must not be equal to an object of another type", map1.equals("not a map"));
    }
}

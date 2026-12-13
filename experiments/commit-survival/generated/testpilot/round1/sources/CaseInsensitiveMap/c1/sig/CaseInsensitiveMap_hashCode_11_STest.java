package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveMap_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Two maps with the same logical entries but different key capitalisation
        CaseInsensitiveMap<String, Integer> map1 = new CaseInsensitiveMap<>();
        map1.put("Key", 1);
        map1.put("Another", 2);

        CaseInsensitiveMap<String, Integer> map2 = new CaseInsensitiveMap<>();
        map2.put("key", 1);
        map2.put("ANOTHER", 2);

        // They should be equal and therefore have identical hash codes
        assertEquals(map1, map2);
        assertEquals(map1.hashCode(), map2.hashCode());

        // Changing one map must change its hash code
        map2.put("newKey", 3);
        assertNotEquals(map1.hashCode(), map2.hashCode());

        // Empty maps must have the same hash code
        CaseInsensitiveMap<String, Integer> empty1 = new CaseInsensitiveMap<>();
        CaseInsensitiveMap<String, Integer> empty2 = new CaseInsensitiveMap<>();
        assertEquals(empty1.hashCode(), empty2.hashCode());
    }
}

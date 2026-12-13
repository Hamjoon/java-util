package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link CompactMap#hashCode()}.
 */
public class CompactMap_hashCode_10_SDUTest {

    @Test
    public void testHashCode() {
        // Create a map with a few entries (including a null key)
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", 2);
        map.put(null, 3);

        // Expected hash code is the sum of the hash codes of the entries
        int expected = 0;
        for (Map.Entry<String, Integer> e : map.entrySet()) {
            expected += e.hashCode();
        }
        assertEquals("Hash code should be the sum of entry hash codes", expected, map.hashCode());

        // An equal map (different insertion order) must produce the same hash code
        CompactMap<String, Integer> map2 = new CompactMap<>();
        map2.put(null, 3);
        map2.put("b", 2);
        map2.put("a", 1);
        assertEquals("Equal maps must have identical hash codes", map.hashCode(), map2.hashCode());

        // Changing the map must change its hash code
        int before = map.hashCode();
        map.put("c", 4);
        int after = map.hashCode();
        assertNotEquals("Hash code should change after the map is mutated", before, after);
    }
}

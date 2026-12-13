package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_12_SBDTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        assertEquals("Empty map string representation", "{}", emptyMap.toString());

        // Populate map with several entries, including a null key/value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, null);
        map.put("gamma", 30);

        // Expected order is the insertion order (CompactMap preserves it)
        String expected = "{alpha=10, beta=20, null=null, gamma=30}";
        assertEquals("Map string representation with mixed entries", expected, map.toString());
    }
}

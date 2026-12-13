package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_12_SDTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("Empty map string representation", "{}", empty.toString());

        // Populate map with several entries, including null key and null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, 30);      // null key
        map.put("gamma", null); // null value

        // Expected order is insertion order (CompactMap preserves it)
        String expected = "{alpha=10, beta=20, null=30, gamma=null}";
        assertEquals("Map string representation with mixed entries", expected, map.toString());

        // Verify that modifying the map updates the string accordingly
        map.put("delta", 40);
        expected = "{alpha=10, beta=20, null=30, gamma=null, delta=40}";
        assertEquals("Map string after adding another entry", expected, map.toString());

        // Remove an entry and check the representation again
        map.remove("beta");
        expected = "{alpha=10, null=30, gamma=null, delta=40}";
        assertEquals("Map string after removal", expected, map.toString());
    }
}

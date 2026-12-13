package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_12_SBDUTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> empty = new CompactMap<>();
        assertEquals("{}", empty.toString());

        // Populate map with several entries, including null key and null value
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("a", 1);
        map.put("b", null);
        map.put(null, 3);

        // Expected format follows MapUtilities.mapToString: {key1=value1, key2=value2, ...}
        // CompactMap preserves insertion order, so we expect the entries in the order added.
        String expected = "{a=1, b=null, null=3}";
        assertEquals(expected, map.toString());

        // Verify that the string representation changes when the map is mutated
        map.put("c", 4);
        String expectedAfterPut = "{a=1, b=null, null=3, c=4}";
        assertEquals(expectedAfterPut, map.toString());

        // Remove an entry and check the representation again
        map.remove("b");
        String expectedAfterRemove = "{a=1, null=3, c=4}";
        assertEquals(expectedAfterRemove, map.toString());
    }
}

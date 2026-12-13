package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_13_SBDTest {

    @Test
    public void testToString() {
        // Empty map should produce "{}"
        CompactMap<String, Integer> map = new CompactMap<>();
        assertEquals("{}", map.toString());

        // Populate the map with several entries, including a null key/value
        map.put("alpha", 10);
        map.put("beta", 20);
        map.put(null, null);

        // CompactMap preserves insertion order, so the string should reflect that order
        String expected = "{alpha=10, beta=20, null=null}";
        assertEquals(expected, map.toString());

        // Capture the current string, then mutate the map and verify the string changes accordingly
        String beforeMutation = map.toString();
        map.put("gamma", 30);
        assertNotEquals(beforeMutation, map.toString());
        assertEquals("{alpha=10, beta=20, null=null, gamma=30}", map.toString());
    }
}

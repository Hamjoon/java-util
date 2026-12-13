package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactMap_toString_13_SBTest {

    @Test
    public void testToString() {
        // Test empty CompactMap
        CompactMap<String, Integer> emptyMap = new CompactMap<>();
        String emptyString = emptyMap.toString();
        String expectedEmpty = MapUtilities.mapToString(emptyMap);
        assertEquals("Empty map toString should match MapUtilities output", expectedEmpty, emptyString);

        // Test populated CompactMap
        CompactMap<String, Integer> map = new CompactMap<>();
        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        String actual = map.toString();
        String expected = MapUtilities.mapToString(map);
        assertEquals("Populated map toString should match MapUtilities output", expected, actual);
    }
}

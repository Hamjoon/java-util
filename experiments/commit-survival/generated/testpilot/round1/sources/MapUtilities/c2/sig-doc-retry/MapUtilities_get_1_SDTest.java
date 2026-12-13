package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

public class MapUtilities_get_1_SDTest {

    @Test
    public void testGet() {
        // Normal retrieval
        Map<String, Integer> intMap = new HashMap<>();
        intMap.put("one", 1);
        assertEquals(Integer.valueOf(1), MapUtilities.get(intMap, "one", 0));

        // Missing key returns default
        assertEquals(Integer.valueOf(0), MapUtilities.get(intMap, "two", 0));

        // Null value returns default
        intMap.put("nullKey", null);
        assertEquals(Integer.valueOf(5), MapUtilities.get(intMap, "nullKey", 5));

        // Type mismatch should throw ClassCastException
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap();               // raw type to allow unsafe put
        rawMap.put("bad", "not an integer");
        @SuppressWarnings("unchecked")
        Map<?, Integer> mismatchedMap = (Map<?, Integer>) rawMap;

        try {
            MapUtilities.get(mismatchedMap, "bad", 0);
            fail("Expected ClassCastException due to type mismatch");
        } catch (ClassCastException e) {
            // expected
        }
    }
}

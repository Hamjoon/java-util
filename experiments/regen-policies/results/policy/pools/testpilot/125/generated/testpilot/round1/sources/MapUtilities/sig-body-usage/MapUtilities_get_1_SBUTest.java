package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import org.mockito.Mockito;

public class MapUtilities_get_1_SBUTest {

    @Test
    public void testGet() {
        // ----- Simple map with Integer values -----
        Map<String, Integer> intMap = new HashMap<>();
        intMap.put("one", 1);
        intMap.put("nullValue", null);

        // existing key returns its value
        assertEquals(Integer.valueOf(1), MapUtilities.get(intMap, "one", 99));

        // missing key returns the supplied default
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "two", 99));

        // key present but mapped to null returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(intMap, "nullValue", 99));

        // ----- Map with String values and non‑String keys -----
        Map<Integer, String> strMap = new HashMap<>();
        strMap.put(10, "ten");

        assertEquals("ten", MapUtilities.get(strMap, 10, "default"));
        assertEquals("default", MapUtilities.get(strMap, 20, "default"));

        // ----- Verify interaction with a Mockito mock -----
        @SuppressWarnings("unchecked")
        Map<String, String> mockMap = (Map<String, String>) Mockito.mock(Map.class);
        Mockito.when(mockMap.get("key")).thenReturn("value");
        Mockito.when(mockMap.get("missing")).thenReturn(null);

        // value present
        assertEquals("value", MapUtilities.get(mockMap, "key", "def"));
        Mockito.verify(mockMap).get("key");

        // value absent (null) -> default
        assertEquals("def2", MapUtilities.get(mockMap, "missing", "def2"));
        Mockito.verify(mockMap).get("missing");
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.MapUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link MapUtilities#get(Map, Object, Object)}.
 */
public class MapUtilities_get_1_SBTest {

    @Test
    public void testGet() {
        // ----- Real map scenarios -------------------------------------------------
        Map<String, Integer> realMap = new HashMap<>();
        realMap.put("present", 42);
        realMap.put("nullValue", null);

        // value present -> returns the stored value
        assertEquals(Integer.valueOf(42), MapUtilities.get(realMap, "present", 99));

        // key missing -> returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(realMap, "missing", 99));

        // key present but value is null -> returns the default
        assertEquals(Integer.valueOf(99), MapUtilities.get(realMap, "nullValue", 99));

        // ----- Mockito map scenario -----------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, String> mockMap = (Map<Object, String>) Mockito.mock(Map.class);
        Mockito.when(mockMap.get("key")).thenReturn("value");

        // should return the value supplied by the mock
        String result = MapUtilities.get(mockMap, "key", "default");
        assertEquals("value", result);

        // verify that get was called exactly once with the expected key
        Mockito.verify(mockMap, Mockito.times(1)).get("key");
    }
}

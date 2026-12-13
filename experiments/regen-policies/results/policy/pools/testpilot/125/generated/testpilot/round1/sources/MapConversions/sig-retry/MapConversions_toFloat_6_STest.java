package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // 1. Direct conversion from a Number (Integer) wrapped in a Map
        Integer intVal = 7;
        Map<String, Object> intMap = new HashMap<>();
        intMap.put("value", intVal);
        Float resultFromInt = MapConversions.toFloat(intMap, null);
        assertEquals(Float.valueOf(7.0f), resultFromInt);

        // 2. Direct conversion from a String that can be parsed as a float, wrapped in a Map
        String strVal = "12.34";
        Map<String, Object> strMap = new HashMap<>();
        strMap.put("value", strVal);
        Float resultFromString = MapConversions.toFloat(strMap, null);
        assertEquals(Float.valueOf(12.34f), resultFromString);

        // 3. Null input should yield null (no conversion performed)
        assertNull(MapConversions.toFloat(null, null));

        // 4. Delegation to a Converter for an unsupported type, wrapped in a Map
        Object customObj = new Object();
        Map<String, Object> customMap = new HashMap<>();
        customMap.put("value", customObj);
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(customObj, Float.class)).thenReturn(Float.valueOf(99.9f));

        Float resultFromCustom = MapConversions.toFloat(customMap, mockConverter);
        assertEquals(Float.valueOf(99.9f), resultFromCustom);

        // Verify that the mock was invoked exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(customObj, Float.class);
    }
}

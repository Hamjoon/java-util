package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // 1. Direct conversion from a Number (Integer)
        Integer intVal = 7;
        Float resultFromInt = MapConversions.toFloat(intVal, null);
        assertEquals(Float.valueOf(7.0f), resultFromInt);

        // 2. Direct conversion from a String that can be parsed as a float
        String strVal = "12.34";
        Float resultFromString = MapConversions.toFloat(strVal, null);
        assertEquals(Float.valueOf(12.34f), resultFromString);

        // 3. Null input should yield null (no conversion performed)
        assertNull(MapConversions.toFloat(null, null));

        // 4. Delegation to a Converter for an unsupported type
        Object customObj = new Object();
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(customObj, Float.class)).thenReturn(Float.valueOf(99.9f));

        Float resultFromCustom = MapConversions.toFloat(customObj, mockConverter);
        assertEquals(Float.valueOf(99.9f), resultFromCustom);

        // Verify that the mock was invoked exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(customObj, Float.class);
    }
}

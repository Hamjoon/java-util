package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toBoolean_8_SBTest {

    @Test
    public void testToBoolean() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        // Define converter behavior for non‑Boolean inputs
        when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert(1, Boolean.class)).thenReturn(Boolean.TRUE);
        when(mockConverter.convert("no", Boolean.class)).thenReturn(Boolean.FALSE);
        when(mockConverter.convert(0, Boolean.class)).thenReturn(Boolean.FALSE);

        // -----------------------------------------------------------------
        // 1. Direct Boolean value inside a map should be returned unchanged
        //    and the converter must not be invoked.
        Map<String, Object> mapTrue = new HashMap<>();
        mapTrue.put("value", Boolean.TRUE);
        Boolean directTrue = MapConversions.toBoolean(mapTrue, mockConverter);
        assertSame("Direct Boolean TRUE should be returned unchanged", Boolean.TRUE, directTrue);

        Map<String, Object> mapFalse = new HashMap<>();
        mapFalse.put("value", Boolean.FALSE);
        Boolean directFalse = MapConversions.toBoolean(mapFalse, mockConverter);
        assertSame("Direct Boolean FALSE should be returned unchanged", Boolean.FALSE, directFalse);

        // No conversion should have happened yet
        verify(mockConverter, never()).convert(any(), eq(Boolean.class));

        // -----------------------------------------------------------------
        // 2. Null input should yield null without invoking the converter.
        assertNull("Null input should return null", MapConversions.toBoolean(null, mockConverter));
        verify(mockConverter, never()).convert(isNull(), eq(Boolean.class));

        // -----------------------------------------------------------------
        // 3. String inputs that are not Boolean should be delegated to the converter.
        Map<String, Object> mapYes = new HashMap<>();
        mapYes.put("value", "yes");
        Boolean fromYes = MapConversions.toBoolean(mapYes, mockConverter);
        assertTrue("String \"yes\" should be converted to Boolean TRUE", fromYes);
        verify(mockConverter, times(1)).convert("yes", Boolean.class);

        Map<String, Object> mapNo = new HashMap<>();
        mapNo.put("value", "no");
        Boolean fromNo = MapConversions.toBoolean(mapNo, mockConverter);
        assertFalse("String \"no\" should be converted to Boolean FALSE", fromNo);
        verify(mockConverter, times(1)).convert("no", Boolean.class);

        // -----------------------------------------------------------------
        // 4. Numeric inputs should also be delegated to the converter.
        Map<String, Object> mapOne = new HashMap<>();
        mapOne.put("value", 1);
        Boolean fromOne = MapConversions.toBoolean(mapOne, mockConverter);
        assertTrue("Integer 1 should be converted to Boolean TRUE", fromOne);
        verify(mockConverter, times(1)).convert(1, Boolean.class);

        Map<String, Object> mapZero = new HashMap<>();
        mapZero.put("value", 0);
        Boolean fromZero = MapConversions.toBoolean(mapZero, mockConverter);
        assertFalse("Integer 0 should be converted to Boolean FALSE", fromZero);
        verify(mockConverter, times(1)).convert(0, Boolean.class);

        // Verify no unexpected interactions with the mock.
        verifyNoMoreInteractions(mockConverter);
    }
}

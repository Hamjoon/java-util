package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toInt_4_STest {

    @Test
    public void testToInt() {
        // Arrange – a mock Converter that will be consulted for non‑native conversions
        Converter converter = mock(Converter.class);
        // Use a non‑native object (not a Number, String, or Map) to force delegation to the Converter
        Object nonNative = new Object();
        // When the converter is asked to turn the non‑native object into an Integer, return 123
        when(converter.convert(nonNative, Integer.class)).thenReturn(123);

        // Act & Assert – non‑native conversion via the Converter
        Integer fromObject = MapConversions.toInt(nonNative, converter);
        assertEquals(Integer.valueOf(123), fromObject);
        verify(converter, times(1)).convert(nonNative, Integer.class);

        // Act & Assert – direct Integer should be returned unchanged and must not invoke the Converter
        Integer direct = 7;
        Integer fromInteger = MapConversions.toInt(direct, converter);
        assertEquals(direct, fromInteger);
        // No further interactions with the mock after the first conversion
        verifyNoMoreInteractions(converter);

        // Act & Assert – null input should yield null without touching the Converter
        Integer fromNull = MapConversions.toInt(null, converter);
        assertNull(fromNull);
        // Still no additional interactions
        verifyNoMoreInteractions(converter);
    }
}

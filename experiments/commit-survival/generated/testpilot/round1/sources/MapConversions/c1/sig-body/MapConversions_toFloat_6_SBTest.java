package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toFloat_6_SBTest {

    @Test
    public void testToFloat() {
        // Arrange: a simple non‑map source object (String) and a mock Converter
        String source = "5.5";
        @SuppressWarnings("unchecked")
        Converter<Float> mockConverter = mock(Converter.class);
        when(mockConverter.convert(source, Float.class)).thenReturn(5.5f);

        // Act: invoke the static toFloat method
        Float result = MapConversions.toFloat(source, mockConverter);

        // Assert: the result is the Float supplied by the mock and the converter was called correctly
        assertEquals(Float.valueOf(5.5f), result);
        verify(mockConverter, times(1)).convert(source, Float.class);
        verifyNoMoreInteractions(mockConverter);
    }
}

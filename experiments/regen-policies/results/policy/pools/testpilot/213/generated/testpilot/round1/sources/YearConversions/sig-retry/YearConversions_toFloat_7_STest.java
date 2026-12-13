package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        Object unknown = new Object();

        Integer intYear = 2022;
        Long longYear = 1999L;
        String strYear = "2005";
        java.time.Year javaYear = java.time.Year.of(2010);

        // Mock the Converter to return the expected float values for each input type
        when(mockConverter.convert(eq(intYear), eq(Float.class))).thenReturn(2022.0f);
        when(mockConverter.convert(eq(longYear), eq(Float.class))).thenReturn(1999.0f);
        when(mockConverter.convert(eq(strYear), eq(Float.class))).thenReturn(2005.0f);
        when(mockConverter.convert(eq(javaYear), eq(Float.class))).thenReturn(2010.0f);
        when(mockConverter.convert(eq(unknown), eq(Float.class))).thenReturn(5.5f);

        // Act & Assert

        // 1. Integer conversion (delegated to Converter)
        float resultInt = YearConversions.toFloat(intYear, mockConverter);
        assertEquals(2022.0f, resultInt, 0.00001f);

        // 2. Long conversion (delegated to Converter)
        float resultLong = YearConversions.toFloat(longYear, mockConverter);
        assertEquals(1999.0f, resultLong, 0.00001f);

        // 3. String parsing (delegated to Converter)
        float resultStr = YearConversions.toFloat(strYear, mockConverter);
        assertEquals(2005.0f, resultStr, 0.00001f);

        // 4. java.time.Year handling (delegated to Converter)
        float resultJavaYear = YearConversions.toFloat(javaYear, mockConverter);
        assertEquals(2010.0f, resultJavaYear, 0.00001f);

        // 5. Fallback to Converter for unknown type
        float resultUnknown = YearConversions.toFloat(unknown, mockConverter);
        assertEquals(5.5f, resultUnknown, 0.00001f);

        // Verify that the mock converter was invoked exactly once for each distinct argument
        verify(mockConverter, times(1)).convert(eq(intYear), eq(Float.class));
        verify(mockConverter, times(1)).convert(eq(longYear), eq(Float.class));
        verify(mockConverter, times(1)).convert(eq(strYear), eq(Float.class));
        verify(mockConverter, times(1)).convert(eq(javaYear), eq(Float.class));
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Float.class));
        verifyNoMoreInteractions(mockConverter);
    }
}

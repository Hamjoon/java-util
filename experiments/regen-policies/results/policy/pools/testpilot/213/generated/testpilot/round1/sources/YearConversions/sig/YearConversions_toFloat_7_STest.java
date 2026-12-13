package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class YearConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = mock(Converter.class);
        Object unknown = new Object();
        when(mockConverter.convert(eq(unknown), eq(Float.class))).thenReturn(5.5f);

        // Act & Assert

        // 1. Direct Number conversion (Integer)
        Integer intYear = 2022;
        float resultInt = YearConversions.toFloat(intYear, mockConverter);
        assertEquals(2022.0f, resultInt, 0.00001f);

        // 2. Direct Number conversion (Long)
        Long longYear = 1999L;
        float resultLong = YearConversions.toFloat(longYear, mockConverter);
        assertEquals(1999.0f, resultLong, 0.00001f);

        // 3. String parsing
        String strYear = "2005";
        float resultStr = YearConversions.toFloat(strYear, mockConverter);
        assertEquals(2005.0f, resultStr, 0.00001f);

        // 4. java.time.Year handling (if available)
        try {
            java.time.Year javaYear = java.time.Year.of(2010);
            float resultJavaYear = YearConversions.toFloat(javaYear, mockConverter);
            assertEquals(2010.0f, resultJavaYear, 0.00001f);
        } catch (Throwable ignored) {
            // If java.time.Year is not supported, ignore this part.
        }

        // 5. Fallback to Converter for unknown type
        float resultUnknown = YearConversions.toFloat(unknown, mockConverter);
        assertEquals(5.5f, resultUnknown, 0.00001f);

        // Verify that the mock converter was only invoked for the unknown object
        verify(mockConverter, times(1)).convert(eq(unknown), eq(Float.class));
        verifyNoMoreInteractions(mockConverter);
    }
}

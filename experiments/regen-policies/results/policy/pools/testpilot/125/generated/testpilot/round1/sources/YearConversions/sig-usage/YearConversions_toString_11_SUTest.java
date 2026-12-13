package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toString_11_SUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter converter = mock(Converter.class);
        // Default behavior for non‑Year objects
        when(converter.convert(any(), eq(String.class))).thenReturn("converted");

        Year year = Year.of(2023);
        Integer number = 42;

        // Act
        String yearResult = YearConversions.toString(year, converter);
        String numberResult = YearConversions.toString(number, converter);
        String nullResult = YearConversions.toString(null, converter);

        // Assert
        // Year should be converted using its own toString, not the converter
        assertEquals("2023", yearResult);
        verify(converter, never()).convert(eq(year), eq(String.class));

        // Non‑Year should be delegated to the converter
        assertEquals("converted", numberResult);
        verify(converter, times(1)).convert(eq(number), eq(String.class));

        // Null input should return null and not call the converter
        assertNull(nullResult);
        verify(converter, never()).convert(isNull(), eq(String.class));
    }
}

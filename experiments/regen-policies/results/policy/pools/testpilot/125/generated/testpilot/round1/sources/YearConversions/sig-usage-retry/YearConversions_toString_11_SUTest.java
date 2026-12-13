package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.time.Year;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toString_11_SUTest {

    @Test
    public void testYearToString() {
        // Arrange
        Converter converter = mock(Converter.class);
        // Default behavior for non‑Year objects (should not be used in this test)
        when(converter.convert(any(), eq(String.class))).thenReturn("converted");

        Year year = Year.of(2023);

        // Act
        String yearResult = YearConversions.toString(year, converter);
        String nullResult = YearConversions.toString(null, converter);

        // Assert
        // Year should be converted using its own toString, not the converter
        assertEquals("2023", yearResult);
        verify(converter, never()).convert(eq(year), eq(String.class));

        // Null input should return null and not call the converter
        assertNull(nullResult);
        verify(converter, never()).convert(isNull(), eq(String.class));
    }

    @Test
    public void testNonYearThrowsClassCastException() {
        // Arrange
        Converter converter = mock(Converter.class);
        Integer number = 42;

        // Act & Assert
        try {
            YearConversions.toString(number, converter);
            fail("Expected ClassCastException to be thrown for non‑Year input");
        } catch (ClassCastException e) {
            // Expected exception – verify that the converter was never invoked
            verify(converter, never()).convert(any(), eq(String.class));
        }
    }
}

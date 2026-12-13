package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NumberConversions_toInt_5_STest {

    // a simple custom type to force the use of the Converter
    private static class MyNumber {}

    @Test
    public void testToInt() {
        // 1. Direct conversion from a Number (Long) – no converter needed
        Long longValue = 9876543210L;
        int intFromLong = NumberConversions.toInt(longValue, null);
        assertEquals("Long should be converted via intValue()", longValue.intValue(), intFromLong);

        // 2. Conversion from a numeric String – use a mocked Converter
        String numericString = "12345";
        Converter mockConverter = mock(Converter.class);
        // configure mock to handle String → Integer conversion
        when(mockConverter.convert(eq(numericString), eq(Integer.class))).thenReturn(12345);
        // also configure mock for MyNumber → Integer conversion (used later)
        MyNumber myNumber = new MyNumber();
        when(mockConverter.convert(eq(myNumber), eq(Integer.class))).thenReturn(42);

        int intFromString = NumberConversions.toInt(numericString, mockConverter);
        assertEquals("String containing digits should be parsed as int", 12345, intFromString);

        // 3. Null input – should return 0 (the typical default for primitive int conversion)
        int intFromNull = NumberConversions.toInt(null, null);
        assertEquals("Null should be converted to 0", 0, intFromNull);

        // 4. Use the mocked Converter for a type that NumberConversions cannot handle itself
        int intFromConverter = NumberConversions.toInt(myNumber, mockConverter);
        assertEquals("Converter should be invoked for unknown types", 42, intFromConverter);

        // Verify that the converter was called exactly once for each distinct conversion
        verify(mockConverter, times(1)).convert(eq(numericString), eq(Integer.class));
        verify(mockConverter, times(1)).convert(eq(myNumber), eq(Integer.class));
    }
}

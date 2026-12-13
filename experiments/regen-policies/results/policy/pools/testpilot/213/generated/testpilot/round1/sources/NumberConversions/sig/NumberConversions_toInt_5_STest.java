package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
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

        // 2. Direct conversion from a numeric String – no converter needed
        String numericString = "12345";
        int intFromString = NumberConversions.toInt(numericString, null);
        assertEquals("String containing digits should be parsed as int", 12345, intFromString);

        // 3. Null input – should return 0 (the typical default for primitive int conversion)
        int intFromNull = NumberConversions.toInt(null, null);
        assertEquals("Null should be converted to 0", 0, intFromNull);

        // 4. Use a mocked Converter for a type that NumberConversions cannot handle itself
        Converter mockConverter = mock(Converter.class);
        MyNumber myNumber = new MyNumber();

        // Configure the mock: when asked to convert MyNumber to Integer, return 42
        when(mockConverter.convert(eq(myNumber), eq(Integer.class))).thenReturn(42);

        int intFromConverter = NumberConversions.toInt(myNumber, mockConverter);
        assertEquals("Converter should be invoked for unknown types", 42, intFromConverter);

        // Verify that the converter was indeed called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(myNumber), eq(Integer.class));
    }
}

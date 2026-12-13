package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toFloat(Object, Converter)}.
 * The method simply delegates to {@code toInt(...)} and returns the result as a {@code float}.
 */
public class YearConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Create a mock Converter – the implementation of toFloat should not invoke it for the
        // simple values we are testing, but we keep it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Integer input – should be returned unchanged as a float.
        Integer intVal = 42;
        float result = YearConversions.toFloat(intVal, mockConverter);
        assertEquals(42.0f, result, 0.0f);
        Mockito.verifyZeroInteractions(mockConverter);

        // 2. String that can be parsed as an int.
        String strVal = "1999";
        result = YearConversions.toFloat(strVal, mockConverter);
        assertEquals(1999.0f, result, 0.0f);
        Mockito.verifyZeroInteractions(mockConverter);

        // 3. java.time.Year – the year number should be used.
        Year yearVal = Year.of(2023);
        result = YearConversions.toFloat(yearVal, mockConverter);
        assertEquals(2023.0f, result, 0.0f);
        Mockito.verifyZeroInteractions(mockConverter);

        // 4. Float input – toInt will truncate, so we expect the truncated value as a float.
        Float floatVal = 12.9f;
        result = YearConversions.toFloat(floatVal, mockConverter);
        assertEquals(12.0f, result, 0.0f);
        Mockito.verifyZeroInteractions(mockConverter);

        // 5. Null input – according to the contract of toInt, null yields 0.
        result = YearConversions.toFloat(null, mockConverter);
        assertEquals(0.0f, result, 0.0f);
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

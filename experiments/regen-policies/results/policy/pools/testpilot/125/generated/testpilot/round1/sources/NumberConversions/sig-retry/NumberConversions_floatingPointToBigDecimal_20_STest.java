package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigDecimal_20_STest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // 1. Direct conversion of a Double – should use BigDecimal.valueOf(double)
        Double doubleVal = 0.1d;
        BigDecimal expectedFromDouble = BigDecimal.valueOf(doubleVal);
        BigDecimal actualFromDouble = NumberConversions.floatingPointToBigDecimal(doubleVal, null);
        assertEquals("Double conversion failed", expectedFromDouble, actualFromDouble);

        // 2. Direct conversion of a Float – the implementation uses BigDecimal.valueOf(float)
        // which converts the float to double first, preserving the exact binary representation.
        Float floatVal = 0.2f;
        BigDecimal expectedFromFloat = BigDecimal.valueOf(floatVal);
        BigDecimal actualFromFloat = NumberConversions.floatingPointToBigDecimal(floatVal, null);
        assertEquals("Float conversion failed", expectedFromFloat, actualFromFloat);

        // 3. Passing an existing BigDecimal – should return the same instance (or an equal one)
        BigDecimal original = new BigDecimal("12345.6789");
        BigDecimal fromBigDecimal = NumberConversions.floatingPointToBigDecimal(original, null);
        // The method may return the same instance or an equal one; we only require equality.
        assertEquals("BigDecimal pass‑through failed", original, fromBigDecimal);

        // 4. Conversion of a String that represents a number – should delegate to the Converter
        String stringNumber = "9876.54321";
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal convertedFromString = new BigDecimal(stringNumber);
        Mockito.when(mockConverter.convert(stringNumber, BigDecimal.class)).thenReturn(convertedFromString);

        BigDecimal resultFromString = NumberConversions.floatingPointToBigDecimal(stringNumber, mockConverter);
        assertEquals("String conversion via Converter failed", convertedFromString, resultFromString);
        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(stringNumber, BigDecimal.class);
    }
}

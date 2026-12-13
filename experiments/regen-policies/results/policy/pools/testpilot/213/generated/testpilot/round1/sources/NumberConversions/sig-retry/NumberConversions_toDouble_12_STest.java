package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link NumberConversions#toDouble(Object, Converter)}.
 */
public class NumberConversions_toDouble_12_STest {

    private static final double DELTA = 1e-9; // tolerance for floating‑point comparisons

    @Test
    public void testToDouble() {
        // 1. Direct conversion of numeric types
        assertEquals(10.0, NumberConversions.toDouble(10, null), DELTA);
        assertEquals(3.14, NumberConversions.toDouble(3.14f, null), DELTA);
        assertEquals(-2.5, NumberConversions.toDouble(-2.5d, null), DELTA);
        assertEquals(0.0, NumberConversions.toDouble(null, null), DELTA);

        // 2. Conversion of a numeric string (no converter needed)
        assertEquals(123.456, NumberConversions.toDouble("123.456", null), DELTA);
        assertEquals(-78.9, NumberConversions.toDouble("-78.9", null), DELTA);

        // 3. When the object cannot be converted directly, the supplied Converter should be used.
        //    We'll mock a Converter that returns a specific Double for a given input.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(eq("customObject"), eq(Double.class))).thenReturn(7.89);

        // The string "customObject" is not a numeric value, so NumberConversions should delegate to the converter.
        double result = NumberConversions.toDouble("customObject", mockConverter);
        assertEquals(7.89, result, DELTA);

        // Verify that the converter was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq("customObject"), eq(Double.class));

        // 4. Ensure that if the converter returns null, NumberConversions falls back to 0.0
        Mockito.when(mockConverter.convert(eq("nullResult"), eq(Double.class))).thenReturn(null);
        double nullResult = NumberConversions.toDouble("nullResult", mockConverter);
        assertEquals(0.0, nullResult, DELTA);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq("nullResult"), eq(Double.class));
    }
}

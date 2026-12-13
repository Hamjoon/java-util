package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toDouble(Object, Converter)}.
 */
public class YearConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – the current implementation of toDouble does not use it,
        // but we pass it to satisfy the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // Integer input should be converted to a double with the same numeric value.
        double fromInt = YearConversions.toDouble(Integer.valueOf(7), converter);
        assertEquals(7.0, fromInt, 0.000001);

        // String containing a numeric value should be parsed and returned as a double.
        double fromString = YearConversions.toDouble("12", converter);
        assertEquals(12.0, fromString, 0.000001);

        // A Double input should be truncated to its integer part (because toDouble delegates to toInt).
        double fromDouble = YearConversions.toDouble(Double.valueOf(4.5), converter);
        assertEquals(4.0, fromDouble, 0.000001);

        // Verify that the mock Converter was never interacted with – the method under test
        // does not delegate to the Converter.
        Mockito.verifyZeroInteractions(converter);
    }
}

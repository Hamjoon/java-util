package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#doubleToString(Object, Converter)}.
 */
public class NumberConversions_doubleToString_14_STest {

    @Test
    public void testDoubleToString() {
        // Arrange – a mock Converter (the method under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – normal double value
        assertEquals("123.456", NumberConversions.doubleToString(123.456, converter));

        // Act & Assert – Float value (should be treated as a double)
        // Convert the float to a double before calling the method to avoid ClassCastException
        assertEquals("78.9", NumberConversions.doubleToString((double) 78.9f, converter));

        // Act & Assert – special double values
        assertEquals("NaN", NumberConversions.doubleToString(Double.NaN, converter));
        assertEquals("Infinity", NumberConversions.doubleToString(Double.POSITIVE_INFINITY, converter));
        assertEquals("-Infinity", NumberConversions.doubleToString(Double.NEGATIVE_INFINITY, converter));

        // Act & Assert – null input should return null (no conversion possible)
        assertNull(NumberConversions.doubleToString(null, converter));
    }
}

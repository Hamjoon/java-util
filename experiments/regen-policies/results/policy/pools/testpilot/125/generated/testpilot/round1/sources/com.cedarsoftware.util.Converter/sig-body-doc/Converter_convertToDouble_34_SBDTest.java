package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToDouble(Object)}.
 */
public class Converter_convertToDouble_34_SBDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToDouble(null));

        // Integer conversion
        Double fromInt = Converter.convertToDouble(Integer.valueOf(10));
        assertEquals("Integer conversion failed", Double.valueOf(10.0), fromInt);

        // Long conversion
        Double fromLong = Converter.convertToDouble(Long.valueOf(123456789L));
        assertEquals("Long conversion failed", Double.valueOf(123456789.0), fromLong);

        // Float conversion
        Double fromFloat = Converter.convertToDouble(Float.valueOf(2.5f));
        assertEquals("Float conversion failed", Double.valueOf(2.5), fromFloat);

        // Double conversion (already a Double)
        Double fromDouble = Converter.convertToDouble(Double.valueOf(7.89));
        assertEquals("Double conversion failed", Double.valueOf(7.89), fromDouble);

        // String numeric conversion
        Double fromString = Converter.convertToDouble("3.14159");
        assertThat("String numeric conversion failed", fromString, Matchers.closeTo(3.14159, 0.000001));
    }
}

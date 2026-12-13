package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convertToFloat_30_SBDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // numeric types
        assertEquals(Float.valueOf(42f), Converter.convertToFloat(Integer.valueOf(42)));
        assertEquals(Float.valueOf(3.14f), Converter.convertToFloat(Double.valueOf(3.14)));
        // use a Double to represent a non‑integral value; Long can only hold whole numbers
        assertEquals(Float.valueOf(-7.5f), Converter.convertToFloat(Double.valueOf(-7.5)));

        // String representations of numbers
        assertEquals(Float.valueOf(7.5f), Converter.convertToFloat("7.5"));
        assertEquals(Float.valueOf(2.0f), Converter.convertToFloat(" 2 "));

        // Invalid conversion – expect an IllegalArgumentException (or a subclass)
        try {
            Converter.convertToFloat(Boolean.TRUE);
            fail("Expected an exception when converting a Boolean to Float");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}

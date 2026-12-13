package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToFloat(Object)}.
 */
public class Converter_convertToFloat_31_SBDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToFloat(null));

        // Integer → Float
        Float fromInt = Converter.convertToFloat(Integer.valueOf(42));
        assertEquals("Integer 42 should become Float 42.0", Float.valueOf(42f), fromInt);

        // Double → Float (allow small rounding delta)
        Float fromDouble = Converter.convertToFloat(Double.valueOf(3.14));
        assertEquals("Double 3.14 should become Float 3.14", 3.14f, fromDouble, 0.0001f);

        // String numeric → Float
        Float fromString = Converter.convertToFloat("7.5");
        assertEquals("String \"7.5\" should become Float 7.5", Float.valueOf(7.5f), fromString);

        // Non‑numeric String should cause a conversion exception (any RuntimeException is acceptable)
        try {
            Converter.convertToFloat("not-a-number");
            fail("Expected a RuntimeException when converting a non‑numeric String");
        } catch (RuntimeException e) {
            // Verify that the exception is indeed a runtime exception (the exact type is implementation‑specific)
            assertThat(e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}

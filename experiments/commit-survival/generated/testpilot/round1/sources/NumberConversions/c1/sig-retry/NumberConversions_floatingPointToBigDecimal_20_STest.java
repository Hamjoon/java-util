package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#floatingPointToBigDecimal(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigDecimal_20_STest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // Create a dummy Converter – the method under test does not use it for
        // true floating‑point values, but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // ----- Double conversion -------------------------------------------------
        Double doubleValue = 123.456;
        BigDecimal fromDouble = NumberConversions.floatingPointToBigDecimal(doubleValue, mockConverter);
        // The conversion should preserve the exact decimal representation.
        assertEquals(new BigDecimal("123.456"), fromDouble);

        // ----- Float conversion --------------------------------------------------
        Float floatValue = 78.9f;
        BigDecimal fromFloat = NumberConversions.floatingPointToBigDecimal(floatValue, mockConverter);
        // The implementation converts a Float via Double, which yields the
        // canonical Double string representation.  Use Double.toString for the
        // expected value.
        assertEquals(new BigDecimal(Double.toString(floatValue)), fromFloat);

        // ----- BigDecimal passthrough --------------------------------------------
        BigDecimal original = new BigDecimal("10.01");
        BigDecimal fromBigDecimal = NumberConversions.floatingPointToBigDecimal(original, mockConverter);
        // When the source is already a BigDecimal the method should return it unchanged (or an equal value).
        assertEquals(original, fromBigDecimal);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for NumberConversions.floatingPointToBigDecimal(Object, Converter).
 * The method simply delegates to NumberConversions.toDouble(...) and wraps the result
 * with BigDecimal.valueOf(...).  This test verifies that the conversion works for
 * several common floating‑point inputs and that the resulting BigDecimal matches the
 * expected value.
 */
public class NumberConversions_floatingPointToBigDecimal_20_SBTest {

    @Test
    public void testFloatingPointToBigDecimal() {
        // 1. Direct Double input – should produce an identical BigDecimal
        BigDecimal fromDouble = NumberConversions.floatingPointToBigDecimal(Double.valueOf(1.23), null);
        assertEquals("Double conversion failed", BigDecimal.valueOf(1.23), fromDouble);

        // 2. Float input – should be widened to double and then wrapped
        BigDecimal fromFloat = NumberConversions.floatingPointToBigDecimal(Float.valueOf(2.5f), null);
        assertEquals("Float conversion failed", BigDecimal.valueOf(2.5), fromFloat);

        // 3. Integer input – although not a floating‑point type, toDouble will coerce it to double
        BigDecimal fromInteger = NumberConversions.floatingPointToBigDecimal(Integer.valueOf(5), null);
        assertEquals("Integer conversion failed", BigDecimal.valueOf(5.0), fromInteger);

        // 4. Long input – same coercion logic as Integer
        BigDecimal fromLong = NumberConversions.floatingPointToBigDecimal(Long.valueOf(9L), null);
        assertEquals("Long conversion failed", BigDecimal.valueOf(9.0), fromLong);

        // 5. Null input – the method should throw a NullPointerException (as toDouble does)
        try {
            NumberConversions.floatingPointToBigDecimal(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

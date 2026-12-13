package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#toFloat(Object, Converter)}.
 */
public class NumberConversions_toFloat_9_SBTest {

    @Test
    public void testToFloat() {
        // Simple numeric conversions
        assertEquals(5.0f, NumberConversions.toFloat(Integer.valueOf(5), null), 0.0f);
        assertEquals(3.14f, NumberConversions.toFloat(Double.valueOf(3.14), null), 0.0001f);
        assertEquals(123456789.0f, NumberConversions.toFloat(Long.valueOf(123456789L), null), 0.0f);
        assertEquals(2.5f, NumberConversions.toFloat(new BigDecimal("2.5"), null), 0.0001f);

        // Null input should result in NullPointerException
        try {
            NumberConversions.toFloat(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected
        }

        // Non‑Number input should result in ClassCastException
        try {
            NumberConversions.toFloat("not a number", null);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}

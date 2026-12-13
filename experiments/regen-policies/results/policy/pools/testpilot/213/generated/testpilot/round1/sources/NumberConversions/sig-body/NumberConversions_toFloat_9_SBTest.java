package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class NumberConversions_toFloat_9_SBTest {

    @Test
    public void testToFloat() {
        // Integer → float
        assertEquals(5.0f, NumberConversions.toFloat(Integer.valueOf(5), null), 0.0f);

        // Double → float
        assertEquals(5.5f, NumberConversions.toFloat(Double.valueOf(5.5), null), 0.0f);

        // Long → float
        assertEquals(10.0f, NumberConversions.toFloat(Long.valueOf(10L), null), 0.0f);

        // Float → float (identity)
        assertEquals(2.5f, NumberConversions.toFloat(Float.valueOf(2.5f), null), 0.0f);

        // BigDecimal → float (approximate)
        BigDecimal bd = new BigDecimal("123.456");
        assertEquals(123.456f, NumberConversions.toFloat(bd, null), 0.0001f);

        // Non‑Number argument should cause ClassCastException
        try {
            NumberConversions.toFloat("not a number", null);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected path
        }

        // Null argument should cause NullPointerException
        try {
            NumberConversions.toFloat(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

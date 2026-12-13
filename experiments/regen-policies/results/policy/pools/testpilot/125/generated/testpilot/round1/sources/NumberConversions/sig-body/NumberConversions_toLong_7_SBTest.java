package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class NumberConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // Simple Number types
        assertEquals(42L, NumberConversions.toLong(Integer.valueOf(42), null));
        assertEquals(3L, NumberConversions.toLong(Double.valueOf(3.14), null));

        // BigDecimal conversion (truncates fractional part)
        BigDecimal bd = new BigDecimal("1234567890123456789");
        assertEquals(1234567890123456789L, NumberConversions.toLong(bd, null));

        // Non‑Number input should throw ClassCastException
        try {
            NumberConversions.toLong("not a number", null);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Null input should throw NullPointerException
        try {
            NumberConversions.toLong(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}

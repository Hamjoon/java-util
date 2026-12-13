package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.math.BigDecimal;

public class NumberConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // The Converter argument is ignored by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Standard Number subclasses
        assertEquals(42L, NumberConversions.toLong(Integer.valueOf(42), mockConverter));
        assertEquals(1234567890123L, NumberConversions.toLong(Long.valueOf(1234567890123L), mockConverter));
        assertEquals(3L, NumberConversions.toLong(Double.valueOf(3.14), mockConverter)); // truncates toward zero
        assertEquals(999L, NumberConversions.toLong(new BigInteger("999"), mockConverter));
        assertEquals(555L, NumberConversions.toLong(new BigDecimal("555.99"), mockConverter)); // truncates fractional part

        // Non‑Number input should cause a ClassCastException
        try {
            NumberConversions.toLong("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Null input should cause a NullPointerException
        try {
            NumberConversions.toLong(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}

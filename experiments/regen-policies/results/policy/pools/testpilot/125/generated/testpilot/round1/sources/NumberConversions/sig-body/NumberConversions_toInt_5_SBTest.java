package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toInt_5_SBTest {

    @Test
    public void testToInt() {
        // Create a mock Converter – the method under test should never use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Normal Number conversions
        assertEquals(42, NumberConversions.toInt(Integer.valueOf(42), mockConverter));

        long longValue = 1234567890123L;
        assertEquals((int) longValue, NumberConversions.toInt(Long.valueOf(longValue), mockConverter));

        assertEquals(3, NumberConversions.toInt(Double.valueOf(3.99), mockConverter));

        assertEquals(7, NumberConversions.toInt(new java.math.BigDecimal("7.123"), mockConverter));

        // Null input should throw NullPointerException
        try {
            NumberConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }

        // Non‑Number input should throw ClassCastException
        try {
            NumberConversions.toInt("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}

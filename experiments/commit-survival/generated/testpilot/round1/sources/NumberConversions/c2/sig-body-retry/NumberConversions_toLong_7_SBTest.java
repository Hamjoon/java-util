package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

public class NumberConversions_toLong_7_SBTest {

    @Test
    public void testToLong() {
        // Simple Number types
        assertEquals(123L, NumberConversions.toLong(Long.valueOf(123), null));
        assertEquals(456L, NumberConversions.toLong(Integer.valueOf(456), null));
        assertEquals(789L, NumberConversions.toLong(Double.valueOf(789.99), null));

        // BigDecimal should be truncated to long
        assertEquals(10L, NumberConversions.toLong(new BigDecimal("10.5"), null));

        // Custom Number subclass
        Number customNumber = new Number() {
            @Override public int intValue() { return 5; }
            @Override public long longValue() { return 55L; }
            @Override public float floatValue() { return 5.5f; }
            @Override public double doubleValue() { return 5.55; }
        };
        assertEquals(55L, NumberConversions.toLong(customNumber, null));

        // Verify that the Converter argument is not used
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals(1L, NumberConversions.toLong(Byte.valueOf((byte)1), mockConverter));
        Mockito.verifyNoInteractions(mockConverter); // updated for newer Mockito versions

        // Non‑Number input should throw ClassCastException
        try {
            NumberConversions.toLong("not a number", null);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}

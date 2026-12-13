package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // The method does not use the Converter, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Simple positive values
        assertEquals((byte) 5, NumberConversions.toByte((byte) 5, mockConverter));
        assertEquals((byte) 123, NumberConversions.toByte(Integer.valueOf(123), mockConverter));

        // Overflow behavior (130 -> -126 because of two's‑complement truncation to a byte)
        assertEquals((byte) -126, NumberConversions.toByte(Integer.valueOf(130), mockConverter));

        // Fractional numbers are truncated toward zero
        assertEquals((byte) 12, NumberConversions.toByte(Double.valueOf(12.9), mockConverter));

        // Negative values
        assertEquals((byte) -5, NumberConversions.toByte(Long.valueOf(-5L), mockConverter));

        // Passing a non‑Number should result in a ClassCastException
        try {
            NumberConversions.toByte("not a number", mockConverter);
            fail("Expected ClassCastException when passing a non‑Number");
        } catch (ClassCastException expected) {
            // expected
        }

        // Passing null should result in a NullPointerException
        try {
            NumberConversions.toByte(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}

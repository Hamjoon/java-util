package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Create a mock Converter – the implementation does not use it, but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Simple byte value
        assertEquals((byte) 5, NumberConversions.toByte((byte) 5, mockConverter));

        // Integer within byte range
        assertEquals((byte) 100, NumberConversions.toByte(Integer.valueOf(100), mockConverter));

        // Integer that overflows the byte range (130 -> -126)
        assertEquals((byte) -126, NumberConversions.toByte(Integer.valueOf(130), mockConverter));

        // Negative long value
        assertEquals((byte) -1, NumberConversions.toByte(Long.valueOf(-1L), mockConverter));

        // Double value is truncated toward zero (2.9 -> 2)
        assertEquals((byte) 2, NumberConversions.toByte(Double.valueOf(2.9), mockConverter));

        // Passing a non‑Number should result in a ClassCastException
        try {
            NumberConversions.toByte("123", mockConverter);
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

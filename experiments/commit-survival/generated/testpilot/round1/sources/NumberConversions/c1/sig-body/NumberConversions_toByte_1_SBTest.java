package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // The Converter argument is not used by the implementation, a mock is sufficient.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Simple positive values – all should yield the same byte value.
        assertEquals((byte) 5, NumberConversions.toByte((byte) 5, mockConverter));
        assertEquals((byte) 5, NumberConversions.toByte((short) 5, mockConverter));
        assertEquals((byte) 5, NumberConversions.toByte(5, mockConverter));
        assertEquals((byte) 5, NumberConversions.toByte(5L, mockConverter));
        assertEquals((byte) 5, NumberConversions.toByte(5.0f, mockConverter));
        assertEquals((byte) 5, NumberConversions.toByte(5.0d, mockConverter));

        // Values that overflow the signed‑byte range (-128..127).
        assertEquals((byte) -126, NumberConversions.toByte(130, mockConverter));   // 130 → -126
        assertEquals((byte) -128, NumberConversions.toByte(128, mockConverter));   // 128 → -128
        assertEquals((byte) -1,   NumberConversions.toByte(255, mockConverter));   // 255 → -1

        // Negative values.
        assertEquals((byte) -5, NumberConversions.toByte(-5, mockConverter));

        // A non‑Number argument must cause a ClassCastException.
        try {
            NumberConversions.toByte("not a number", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected path
        }

        // A null argument must cause a NullPointerException.
        try {
            NumberConversions.toByte(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}

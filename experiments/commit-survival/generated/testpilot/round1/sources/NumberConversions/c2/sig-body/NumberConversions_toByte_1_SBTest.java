package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Simple, exact conversions
        assertEquals((byte)5, NumberConversions.toByte((byte)5, null));
        assertEquals((byte)10, NumberConversions.toByte(Integer.valueOf(10), null));
        assertEquals((byte)-1, NumberConversions.toByte(Long.valueOf(-1L), null));
        assertEquals((byte)0, NumberConversions.toByte(Double.valueOf(0.0), null));

        // Overflow – Java truncates to the low‑order 8 bits (signed)
        assertEquals((byte)-126, NumberConversions.toByte(Integer.valueOf(130), null));

        // Converter argument is ignored – verify that a mock can be passed without issue
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals((byte)7, NumberConversions.toByte(Short.valueOf((short)7), mockConverter));

        // Non‑Number input should result in a ClassCastException
        try {
            NumberConversions.toByte("not a number", null);
            fail("Expected ClassCastException when converting a non‑Number");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}

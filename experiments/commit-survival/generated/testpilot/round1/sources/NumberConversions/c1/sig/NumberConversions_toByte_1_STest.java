package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toByte(Object, Converter)}.
 */
public class NumberConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Create a mock Converter – it will only be used for a custom object case.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct conversion from a Number (Integer)
        assertEquals((byte) 123, NumberConversions.toByte(Integer.valueOf(123), converter));

        // 2. Conversion from a numeric String
        assertEquals((byte) 45, NumberConversions.toByte("45", converter));

        // 3. Conversion from a floating‑point Number (truncates toward zero)
        assertEquals((byte) 12, NumberConversions.toByte(Double.valueOf(12.9), converter));

        // 4. Null input – the implementation returns 0 for null values
        assertEquals((byte) 0, NumberConversions.toByte(null, converter));

        // 5. Delegation to the supplied Converter for an unknown type
        Object custom = new Object();
        Mockito.when(converter.convert(custom, Byte.class)).thenReturn((byte) 7);
        assertEquals((byte) 7, NumberConversions.toByte(custom, converter));
        Mockito.verify(converter, Mockito.times(1)).convert(custom, Byte.class);
    }
}

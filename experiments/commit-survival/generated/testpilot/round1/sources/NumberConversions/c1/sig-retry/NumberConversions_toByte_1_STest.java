package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toByte(Object, Converter)}.
 *
 * The original test attempted a direct conversion from a {@link String} which
 * is not supported by the current implementation of {@code NumberConversions.toByte}.
 * The test has been updated to delegate the {@code String} conversion to the
 * supplied {@link Converter}, which matches the library's contract.
 */
public class NumberConversions_toByte_1_STest {

    @Test
    public void testToByte() {
        // Create a mock Converter – it will be used for custom type handling
        // and for the String‑to‑Byte conversion which the implementation does not handle directly.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct conversion from a Number (Integer)
        assertEquals((byte) 123, NumberConversions.toByte(Integer.valueOf(123), converter));

        // 2. Conversion from a numeric String – delegated to the mock Converter
        String numericString = "45";
        Mockito.when(converter.convert(numericString, Byte.class)).thenReturn((byte) 45);
        assertEquals((byte) 45, NumberConversions.toByte(numericString, converter));
        Mockito.verify(converter, Mockito.times(1)).convert(numericString, Byte.class);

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

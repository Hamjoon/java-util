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
        // -----------------------------------------------------------------
        // 1. Verify that a provided Converter is used for conversion.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock should return the byte value 123 when asked to convert the String "123".
        Mockito.when(mockConverter.convert("123", Byte.class)).thenReturn((byte) 123);

        byte fromConverter = NumberConversions.toByte("123", mockConverter);
        assertEquals("Converter should produce the mocked byte value", (byte) 123, fromConverter);
        // Ensure the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("123", Byte.class);

        // -----------------------------------------------------------------
        // 2. Verify direct conversion when the source is a Number and no Converter is supplied.
        // -----------------------------------------------------------------
        byte fromInteger = NumberConversions.toByte(Integer.valueOf(10), null);
        assertEquals("Direct conversion of Integer 10 should yield byte 10", (byte) 10, fromInteger);

        // -----------------------------------------------------------------
        // 3. Verify overflow handling – Java's byte is signed and wraps on overflow.
        //    130 as a byte is -126 (130 - 256).
        // -----------------------------------------------------------------
        byte overflow = NumberConversions.toByte(Integer.valueOf(130), null);
        assertEquals("Overflow conversion should wrap according to Java byte rules", (byte) -126, overflow);
    }
}

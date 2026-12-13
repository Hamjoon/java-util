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
        // 1. Direct conversion from a Number (no Converter needed)
        assertEquals((byte) 10, NumberConversions.toByte(Integer.valueOf(10), null));

        // 2. Overflow handling – byte is signed and wraps around
        // 200 as a byte = (byte)200 = -56
        assertEquals((byte) -56, NumberConversions.toByte(Integer.valueOf(200), null));

        // 3. Null input – the current implementation throws a NullPointerException.
        // Adjust the test to reflect the actual behaviour.
        try {
            NumberConversions.toByte(null, null);
            fail("Expected NullPointerException when converting a null value");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 4. Conversion of a String via a supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("42", Byte.class)).thenReturn((byte) 42);

        byte fromString = NumberConversions.toByte("42", mockConverter);
        assertEquals((byte) 42, fromString);

        // Verify that the mock Converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("42", Byte.class);
    }
}

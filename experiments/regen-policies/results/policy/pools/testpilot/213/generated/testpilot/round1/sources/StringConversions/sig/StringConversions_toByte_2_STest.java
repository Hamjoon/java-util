package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toByte_2_STest {

    @Test
    public void testToByte() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – various valid conversions
        Byte fromString = StringConversions.toByte("123", converter);
        assertEquals(Byte.valueOf((byte) 123), fromString);

        Byte fromInteger = StringConversions.toByte(Integer.valueOf(45), converter);
        assertEquals(Byte.valueOf((byte) 45), fromInteger);

        Byte fromLong = StringConversions.toByte(Long.valueOf(100L), converter);
        assertEquals(Byte.valueOf((byte) 100), fromLong);

        Byte fromBooleanTrue = StringConversions.toByte(Boolean.TRUE, converter);
        assertEquals(Byte.valueOf((byte) 1), fromBooleanTrue);

        Byte fromBooleanFalse = StringConversions.toByte(Boolean.FALSE, converter);
        assertEquals(Byte.valueOf((byte) 0), fromBooleanFalse);

        // Null input should yield null output
        Byte fromNull = StringConversions.toByte(null, converter);
        assertNull(fromNull);
    }
}

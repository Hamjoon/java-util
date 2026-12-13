package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class StringConversions_toByte_2_STest {

    @Test
    public void testToByte() {
        // Direct conversion from a numeric String
        Byte fromString = StringConversions.toByte("123", null);
        assertEquals(Byte.valueOf((byte) 123), fromString);

        // Direct conversion from a numeric String representing an Integer value
        Byte fromIntegerString = StringConversions.toByte("45", null);
        assertEquals(Byte.valueOf((byte) 45), fromIntegerString);

        // Null input should yield null result
        assertNull(StringConversions.toByte(null, null));

        // Conversion of an unsupported type should be delegated to the provided Converter
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dummy, Byte.class)).thenReturn(Byte.valueOf((byte) 9));

        Byte fromDummy = StringConversions.toByte(dummy, mockConverter);
        assertEquals(Byte.valueOf((byte) 9), fromDummy);
    }
}

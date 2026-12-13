package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toByte(Object, Converter)}.
 */
public class StringConversions_toByte_2_STest {

    /** Simple POJO used for the mock‑converter test. */
    private static class Dummy { }

    @Test
    public void testToByte() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a Number (Integer) – should use Number.byteValue()
        // -----------------------------------------------------------------
        Byte fromInteger = StringConversions.toByte(Integer.valueOf(42), null);
        assertEquals(Byte.valueOf((byte) 42), fromInteger);

        // -----------------------------------------------------------------
        // 2. Direct conversion from a String – should parse the string as a byte
        // -----------------------------------------------------------------
        Byte fromString = StringConversions.toByte("127", null);
        assertEquals(Byte.valueOf((byte) 127), fromString);

        // -----------------------------------------------------------------
        // 3. Null source value – the method should return null (no NPE)
        // -----------------------------------------------------------------
        assertNull(StringConversions.toByte(null, null));

        // -----------------------------------------------------------------
        // 4. Conversion of an arbitrary object via a supplied Converter.
        //    The mock Converter is expected to be invoked with the source object
        //    and the target type (Byte.class) and to return the stubbed value.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Dummy dummy = new Dummy();

        // stub the mock: when asked to convert Dummy → Byte, return 9
        Mockito.when(mockConverter.convert(dummy, Byte.class))
               .thenReturn(Byte.valueOf((byte) 9));

        Byte fromMock = StringConversions.toByte(dummy, mockConverter);
        assertEquals(Byte.valueOf((byte) 9), fromMock);

        // verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Byte.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;

import static org.junit.Assert.*;

public class MapConversions_toBigInteger_10_STest {

    // a simple custom type used to verify that the supplied Converter is consulted
    private static class MyObj {
        // no fields needed
    }

    @Test
    public void testToBigInteger() {
        // --------------------------------------------------------------------
        // 1. Null handling – should return null regardless of the converter.
        // --------------------------------------------------------------------
        assertNull("null input should produce null output", MapConversions.toBigInteger(null, null));

        // --------------------------------------------------------------------
        // 2. Direct numeric conversions – Integer, Long and String values.
        // --------------------------------------------------------------------
        assertEquals("Integer should be converted to equivalent BigInteger",
                BigInteger.valueOf(10),
                MapConversions.toBigInteger(Integer.valueOf(10), null));

        assertEquals("Long should be converted to equivalent BigInteger",
                BigInteger.valueOf(1234567890123L),
                MapConversions.toBigInteger(Long.valueOf(1234567890123L), null));

        assertEquals("String containing a valid integer should be parsed as BigInteger",
                new BigInteger("9876543210"),
                MapConversions.toBigInteger("9876543210", null));

        // --------------------------------------------------------------------
        // 3. Conversion via a supplied Converter for an otherwise unsupported type.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        MyObj custom = new MyObj();

        // The mock is programmed to return a specific BigInteger when asked to convert MyObj.
        Mockito.when(mockConverter.convert(custom, BigInteger.class))
               .thenReturn(BigInteger.valueOf(42));

        BigInteger result = MapConversions.toBigInteger(custom, mockConverter);
        assertEquals("Converter should be invoked for unknown types and its result returned",
                BigInteger.valueOf(42), result);

        // Verify that the mock was indeed called with the expected arguments.
        Mockito.verify(mockConverter).convert(custom, BigInteger.class);
    }
}

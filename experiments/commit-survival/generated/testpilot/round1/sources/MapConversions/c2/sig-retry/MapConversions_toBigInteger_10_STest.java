package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;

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
        assertNull("null map should produce null output",
                MapConversions.toBigInteger(null, "anyKey", null));

        // --------------------------------------------------------------------
        // 2. Direct numeric conversions – Integer, Long and String values.
        // --------------------------------------------------------------------
        Map<String, Object> map = new HashMap<>();

        map.put("int", Integer.valueOf(10));
        assertEquals("Integer should be converted to equivalent BigInteger",
                BigInteger.valueOf(10),
                MapConversions.toBigInteger(map, "int", null));

        map.clear();
        map.put("long", Long.valueOf(1234567890123L));
        assertEquals("Long should be converted to equivalent BigInteger",
                BigInteger.valueOf(1234567890123L),
                MapConversions.toBigInteger(map, "long", null));

        map.clear();
        map.put("string", "9876543210");
        assertEquals("String containing a valid integer should be parsed as BigInteger",
                new BigInteger("9876543210"),
                MapConversions.toBigInteger(map, "string", null));

        // --------------------------------------------------------------------
        // 3. Conversion via a supplied Converter for an otherwise unsupported type.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        MyObj custom = new MyObj();

        // The mock is programmed to return a specific BigInteger when asked to convert MyObj.
        Mockito.when(mockConverter.convert(custom, BigInteger.class))
               .thenReturn(BigInteger.valueOf(42));

        map.clear();
        map.put("custom", custom);
        BigInteger result = MapConversions.toBigInteger(map, "custom", mockConverter);
        assertEquals("Converter should be invoked for unknown types and its result returned",
                BigInteger.valueOf(42), result);

        // Verify that the mock was indeed called with the expected arguments.
        Mockito.verify(mockConverter).convert(custom, BigInteger.class);
    }
}

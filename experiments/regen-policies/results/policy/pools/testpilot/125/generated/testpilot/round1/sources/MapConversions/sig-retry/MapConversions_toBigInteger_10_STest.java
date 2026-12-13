package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBigInteger(Object, Converter)}.
 */
public class MapConversions_toBigInteger_10_STest {

    @Test
    public void testToBigInteger() {
        // 1. Null input should return null (no conversion attempted)
        assertNull("Null source should produce null", MapConversions.toBigInteger(null, null));

        // 2. Input already a BigInteger should be returned unchanged
        BigInteger original = new BigInteger("12345678901234567890");
        assertSame("Already a BigInteger should be returned as‑is", original,
                MapConversions.toBigInteger(original, null));

        // 3. Numeric types should be converted correctly
        assertEquals("Integer conversion failed",
                new BigInteger("42"),
                MapConversions.toBigInteger(Integer.valueOf(42), null));

        // Use a long value that fits within the Java long range
        assertEquals("Long conversion failed",
                new BigInteger("1234567890123456789"),
                MapConversions.toBigInteger(Long.valueOf(1234567890123456789L), null));

        // 4. String containing a valid integer representation should be parsed
        assertEquals("String conversion failed",
                new BigInteger("5555555555"),
                MapConversions.toBigInteger("5555555555", null));

        // 5. When the source cannot be directly converted, the supplied Converter should be used.
        //    We create a dummy object and configure a mock Converter to return a specific BigInteger.
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expectedFromConverter = new BigInteger("7777777777");
        Mockito.when(mockConverter.convert(dummy, BigInteger.class)).thenReturn(expectedFromConverter);

        assertEquals("Conversion via supplied Converter failed",
                expectedFromConverter,
                MapConversions.toBigInteger(dummy, mockConverter));

        // Verify that the mock was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, BigInteger.class);
    }
}

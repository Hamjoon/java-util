package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.math.BigDecimal;

public class StringConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // 1. Convert from a numeric String
        assertEquals(new BigInteger("12345"),
                StringConversions.toBigInteger("12345", null));

        // 2. Convert from a numeric String that represents a Long value
        //    (StringConversions.toBigInteger only accepts String sources directly)
        assertEquals(BigInteger.valueOf(9876L),
                StringConversions.toBigInteger("9876", null));

        // 3. Convert from a BigDecimal (scale is ignored, value is taken)
        assertEquals(new BigInteger("5555"),
                StringConversions.toBigInteger(new BigDecimal("5555.00"), null));

        // 4. Null input should return null
        assertNull(StringConversions.toBigInteger(null, null));

        // 5. When the source object cannot be handled directly, the supplied Converter
        //    should be invoked. We mock a Converter to return a predetermined value.
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expected = new BigInteger("7777");
        Mockito.when(mockConverter.convert(customObject, BigInteger.class)).thenReturn(expected);

        assertEquals(expected,
                StringConversions.toBigInteger(customObject, mockConverter));

        // Verify that the mock Converter was actually called with the expected arguments.
        Mockito.verify(mockConverter).convert(customObject, BigInteger.class);
    }
}

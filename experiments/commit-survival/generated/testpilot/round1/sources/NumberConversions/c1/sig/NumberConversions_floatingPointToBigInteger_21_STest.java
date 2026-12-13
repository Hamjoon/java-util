package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#floatingPointToBigInteger(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigInteger_21_STest {

    @Test
    public void testFloatingPointToBigInteger() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of supported floating‑point types – the
        //    Converter must NOT be consulted.
        // -----------------------------------------------------------------
        Converter unusedConverter = Mockito.mock(Converter.class);
        // If the method erroneously calls the converter we want the test to fail.
        Mockito.doThrow(new AssertionError("Converter should not be invoked for a Number"))
               .when(unusedConverter).convert(Mockito.any(), Mockito.any());

        // Double → BigInteger (fractional part is discarded)
        Double d = 123.987;
        BigInteger result = NumberConversions.floatingPointToBigInteger(d, unusedConverter);
        assertEquals(BigInteger.valueOf(123), result);

        // Float → BigInteger (negative value, fractional part discarded)
        Float f = -45.6f;
        result = NumberConversions.floatingPointToBigInteger(f, unusedConverter);
        assertEquals(BigInteger.valueOf(-45), result);

        // BigDecimal → BigInteger (fractional part discarded)
        BigDecimal bd = new BigDecimal("999.999");
        result = NumberConversions.floatingPointToBigInteger(bd, unusedConverter);
        assertEquals(BigInteger.valueOf(999), result);

        // -----------------------------------------------------------------
        // 2. Conversion of a non‑numeric object – the method must delegate to
        //    the supplied Converter.  We stub the converter to return a known
        //    BigInteger value.
        // -----------------------------------------------------------------
        Converter delegatingConverter = Mockito.mock(Converter.class);
        Mockito.when(delegatingConverter.convert(Mockito.eq("42.7"), Mockito.any()))
               .thenReturn(BigInteger.valueOf(42));

        // The string is not a Number, so the converter should be used.
        result = NumberConversions.floatingPointToBigInteger("42.7", delegatingConverter);
        assertEquals(BigInteger.valueOf(42), result);

        // Verify that the converter was indeed called once with the expected arguments.
        Mockito.verify(delegatingConverter, Mockito.times(1))
               .convert(Mockito.eq("42.7"), Mockito.any());
    }
}

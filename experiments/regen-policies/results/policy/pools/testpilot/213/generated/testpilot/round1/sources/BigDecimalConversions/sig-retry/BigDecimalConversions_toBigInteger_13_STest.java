package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BigDecimalConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that will be used only for an
        // unknown source type.
        // ------------------------------------------------------------
        Converter converter = mock(Converter.class);
        Object unknown = new Object();                     // a type that BigDecimalConversions does not handle directly
        when(converter.convert(eq(unknown), eq(BigInteger.class)))
                .thenReturn(BigInteger.TEN);               // the mock will return 10 for the unknown type

        // ------------------------------------------------------------
        // Act & Assert – known source types are converted without delegating
        // to the supplied Converter.
        // ------------------------------------------------------------

        // 1. BigDecimal (originating from a String) → BigInteger
        BigInteger fromBigDecimal = BigDecimalConversions.toBigInteger(new BigDecimal("42"), converter);
        assertEquals(new BigInteger("42"), fromBigDecimal);

        // 2. Double → BigInteger (fractional part is discarded)
        BigInteger fromDouble = BigDecimalConversions.toBigInteger(123.99, converter);
        assertEquals(BigInteger.valueOf(123), fromDouble);

        // 3. BigInteger → BigInteger (should return the same instance)
        BigInteger original = new BigInteger("999");
        BigInteger fromBigInt = BigDecimalConversions.toBigInteger(original, converter);
        assertSame(original, fromBigInt);

        // No interaction with the mock should have happened yet.
        verifyNoInteractions(converter);

        // ------------------------------------------------------------
        // Act & Assert – unknown source type is delegated to the Converter.
        // ------------------------------------------------------------
        BigInteger fromUnknown = BigDecimalConversions.toBigInteger(unknown, converter);
        assertEquals(BigInteger.TEN, fromUnknown);
        verify(converter, times(1)).convert(eq(unknown), eq(BigInteger.class));
    }
}

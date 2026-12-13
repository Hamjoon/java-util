package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.math.BigDecimal;

/**
 * Tests for {@link NumberConversions#floatingPointToBigInteger(Object, Converter)}.
 */
public class NumberConversions_floatingPointToBigInteger_21_STest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Arrange – a mock Converter that should never be invoked for true floating‑point inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – Double input
        Object doubleVal = 123.987;                     // truncates toward zero
        BigInteger fromDouble = NumberConversions.floatingPointToBigInteger(doubleVal, mockConverter);
        assertEquals(new BigInteger("123"), fromDouble);

        // Act & Assert – Float input (negative)
        Object floatVal = -45.6f;                       // truncates toward zero
        BigInteger fromFloat = NumberConversions.floatingPointToBigInteger(floatVal, mockConverter);
        assertEquals(new BigInteger("-45"), fromFloat);

        // Act & Assert – BigDecimal input
        Object bigDecVal = new BigDecimal("9999.999");
        BigInteger fromBigDecimal = NumberConversions.floatingPointToBigInteger(bigDecVal, mockConverter);
        assertEquals(new BigInteger("9999"), fromBigDecimal);

        // Verify that the Converter was never consulted for these floating‑point conversions
        Mockito.verifyNoInteractions(mockConverter);
    }
}

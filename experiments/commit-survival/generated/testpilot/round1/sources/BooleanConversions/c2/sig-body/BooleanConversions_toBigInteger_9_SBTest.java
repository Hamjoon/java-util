package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

public class BooleanConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – true should map to ONE
        BigInteger resultTrue = BooleanConversions.toBigInteger(Boolean.TRUE, converter);
        assertEquals(BigInteger.ONE, resultTrue);

        // Act & Assert – false should map to ZERO
        BigInteger resultFalse = BooleanConversions.toBigInteger(Boolean.FALSE, converter);
        assertEquals(BigInteger.ZERO, resultFalse);

        // Act & Assert – non‑Boolean argument should throw ClassCastException
        try {
            BooleanConversions.toBigInteger("not a boolean", converter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Act & Assert – null argument should throw NullPointerException
        try {
            BooleanConversions.toBigInteger(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}

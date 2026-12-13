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
        // Arrange: a mock Converter (the method ignores it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to BigInteger.ONE
        BigInteger trueResult = BooleanConversions.toBigInteger(Boolean.TRUE, mockConverter);
        assertEquals(BigInteger.ONE, trueResult);

        // Act & Assert: false should map to BigInteger.ZERO
        BigInteger falseResult = BooleanConversions.toBigInteger(Boolean.FALSE, mockConverter);
        assertEquals(BigInteger.ZERO, falseResult);

        // Act & Assert: null input should throw NullPointerException
        try {
            BooleanConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Act & Assert: non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toBigInteger("true", mockConverter);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}

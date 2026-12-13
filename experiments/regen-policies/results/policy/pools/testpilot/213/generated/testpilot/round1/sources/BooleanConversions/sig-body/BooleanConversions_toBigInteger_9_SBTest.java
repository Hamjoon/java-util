package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toBigInteger(Object, Converter)}.
 */
public class BooleanConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to BigInteger.ONE
        Object trueObj = Boolean.TRUE;
        BigInteger resultTrue = BooleanConversions.toBigInteger(trueObj, mockConverter);
        assertEquals("Boolean true should convert to BigInteger.ONE", BigInteger.ONE, resultTrue);

        // Act & Assert: false should map to BigInteger.ZERO
        Object falseObj = Boolean.FALSE;
        BigInteger resultFalse = BooleanConversions.toBigInteger(falseObj, mockConverter);
        assertEquals("Boolean false should convert to BigInteger.ZERO", BigInteger.ZERO, resultFalse);

        // Act & Assert: null should throw NullPointerException because of unboxing
        try {
            BooleanConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException when converting null Boolean");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

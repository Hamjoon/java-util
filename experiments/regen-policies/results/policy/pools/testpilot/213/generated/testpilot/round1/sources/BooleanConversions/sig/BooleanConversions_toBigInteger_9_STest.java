package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.math.BigInteger;

/**
 * Tests for {@link BooleanConversions#toBigInteger(Object, Converter)}.
 */
public class BooleanConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // 1. Direct Boolean conversion – true should become 1, false should become 0.
        BigInteger trueResult = BooleanConversions.toBigInteger(Boolean.TRUE, null);
        assertEquals(BigInteger.ONE, trueResult);

        BigInteger falseResult = BooleanConversions.toBigInteger(Boolean.FALSE, null);
        assertEquals(BigInteger.ZERO, falseResult);

        // 2. Non‑Boolean values should be delegated to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringInput = "456";
        BigInteger expected = new BigInteger("456");

        // Configure the mock to return the expected BigInteger when asked.
        Mockito.when(mockConverter.convert(BigInteger.class, stringInput)).thenReturn(expected);

        BigInteger delegatedResult = BooleanConversions.toBigInteger(stringInput, mockConverter);
        // Verify that the result is exactly the instance returned by the mock.
        assertThat(delegatedResult, Matchers.sameInstance(expected));

        // Ensure the mock was invoked with the correct arguments.
        Mockito.verify(mockConverter).convert(BigInteger.class, stringInput);
    }
}

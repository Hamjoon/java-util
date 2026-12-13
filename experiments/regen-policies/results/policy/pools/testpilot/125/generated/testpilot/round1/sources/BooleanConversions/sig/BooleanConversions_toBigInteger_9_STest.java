package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.math.BigInteger;

/**
 * Tests for {@link BooleanConversions#toBigInteger(Object, Converter)}.
 */
public class BooleanConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – a mock Converter that will be used only for non‑Boolean inputs
        @SuppressWarnings("unchecked")
        Converter<BigInteger> mockConverter = (Converter<BigInteger>) Mockito.mock(Converter.class);
        String stringInput = "12345";
        BigInteger expectedFromString = new BigInteger(stringInput);
        Mockito.when(mockConverter.convert(BigInteger.class, stringInput)).thenReturn(expectedFromString);

        // Act – Boolean true (should be handled directly, no delegation)
        BigInteger resultTrue = BooleanConversions.toBigInteger(Boolean.TRUE, mockConverter);
        // Act – Boolean false (should be handled directly, no delegation)
        BigInteger resultFalse = BooleanConversions.toBigInteger(Boolean.FALSE, mockConverter);
        // Act – non‑Boolean input (delegates to the mock Converter)
        BigInteger resultString = BooleanConversions.toBigInteger(stringInput, mockConverter);

        // Assert – direct Boolean handling
        assertThat("Boolean TRUE should convert to BigInteger.ONE", resultTrue, is(BigInteger.ONE));
        assertThat("Boolean FALSE should convert to BigInteger.ZERO", resultFalse, is(BigInteger.ZERO));

        // Assert – delegation for non‑Boolean input
        assertThat("String input should be converted via the supplied Converter",
                resultString, is(expectedFromString));

        // Verify – the mock Converter was never invoked for Boolean inputs
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.eq(Boolean.TRUE));
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.eq(Boolean.FALSE));

        // Verify – the mock Converter was invoked exactly once for the String input
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(BigInteger.class, stringInput);
    }
}

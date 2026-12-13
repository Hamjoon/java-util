package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_integerTypeToBigInteger_16_STest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // Arrange – a mock Converter that will be used only for non‑numeric input
        @SuppressWarnings("unchecked")
        Converter<BigInteger> mockConverter = (Converter<BigInteger>) Mockito.mock(Converter.class);
        when(mockConverter.convert(eq("123"), eq(BigInteger.class))).thenReturn(new BigInteger("123"));

        // Act & Assert – numeric types should be converted directly without invoking the converter
        assertThat(NumberConversions.integerTypeToBigInteger((byte) 7, mockConverter),
                is(equalTo(BigInteger.valueOf(7L))));
        assertThat(NumberConversions.integerTypeToBigInteger((short) 8, mockConverter),
                is(equalTo(BigInteger.valueOf(8L))));
        assertThat(NumberConversions.integerTypeToBigInteger(9, mockConverter),
                is(equalTo(BigInteger.valueOf(9L))));
        assertThat(NumberConversions.integerTypeToBigInteger(10L, mockConverter),
                is(equalTo(BigInteger.valueOf(10L))));
        assertThat(NumberConversions.integerTypeToBigInteger(BigInteger.valueOf(11L), mockConverter),
                is(sameInstance(BigInteger.valueOf(11L))));

        // Verify that the mock converter was never called for the numeric cases
        verify(mockConverter, never()).convert(any(), any());

        // Act – non‑numeric input should be delegated to the converter
        BigInteger fromString = NumberConversions.integerTypeToBigInteger("123", mockConverter);
        // Assert – result comes from the mock converter
        assertThat(fromString, is(equalTo(new BigInteger("123"))));
        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq("123"), eq(BigInteger.class));

        // Act – null input should simply return null and not touch the converter
        assertNull(NumberConversions.integerTypeToBigInteger(null, mockConverter));
        verifyNoMoreInteractions(mockConverter);
    }
}

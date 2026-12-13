package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toByteZero(Object, Converter)}.
 * The method is expected to always return {@code CommonValues.BYTE_ZERO},
 * i.e. a {@link Byte} with value {@code 0}, regardless of the input value
 * or the supplied {@link Converter}.
 */
public class NumberConversions_toByteZero_2_SBTest {

    @Test
    public void testToByteZero() {
        // Arrange: create a mock Converter – it should never be used.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: invoke toByteZero with a variety of inputs.
        Byte resultNull = NumberConversions.toByteZero(null, mockConverter);
        Byte resultString = NumberConversions.toByteZero("123", mockConverter);
        Byte resultInteger = NumberConversions.toByteZero(42, mockConverter);
        Byte resultByte = NumberConversions.toByteZero((byte) 7, mockConverter);
        Byte resultMock = NumberConversions.toByteZero(mockConverter, mockConverter);

        // All results must be the same zero Byte instance.
        Byte expectedZero = Byte.valueOf((byte) 0);
        assertThat(resultNull,   is(expectedZero));
        assertThat(resultString, is(expectedZero));
        assertThat(resultInteger, is(expectedZero));
        assertThat(resultByte,   is(expectedZero));
        assertThat(resultMock,   is(expectedZero));

        // Verify that the mock Converter was never interacted with.
        // Using verifyNoMoreInteractions which is available in all supported Mockito versions.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}

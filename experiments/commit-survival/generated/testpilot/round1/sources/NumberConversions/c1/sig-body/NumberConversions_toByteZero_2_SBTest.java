package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toByteZero(Object, Converter)}.
 * The method is expected to always return {@code CommonValues.BYTE_ZERO}
 * (a {@link Byte} instance with value {@code 0}) regardless of the input
 * object or the supplied {@link Converter}.
 */
public class NumberConversions_toByteZero_2_SBTest {

    @Test
    public void testToByteZero() {
        // Arrange – create a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method with a variety of input values
        Byte resultFromNull      = NumberConversions.toByteZero(null, mockConverter);
        Byte resultFromString    = NumberConversions.toByteZero("123", mockConverter);
        Byte resultFromInteger   = NumberConversions.toByteZero(42, mockConverter);
        Byte resultFromDouble    = NumberConversions.toByteZero(3.14, mockConverter);
        Byte resultFromObject    = NumberConversions.toByteZero(new Object(), mockConverter);

        // Assert – all results must be a non‑null Byte equal to zero
        Byte expectedZero = Byte.valueOf((byte) 0);
        assertNotNull("Result should never be null", resultFromNull);
        assertNotNull("Result should never be null", resultFromString);
        assertNotNull("Result should never be null", resultFromInteger);
        assertNotNull("Result should never be null", resultFromDouble);
        assertNotNull("Result should never be null", resultFromObject);

        assertEquals("toByteZero should return Byte zero for null input", expectedZero, resultFromNull);
        assertEquals("toByteZero should return Byte zero for String input", expectedZero, resultFromString);
        assertEquals("toByteZero should return Byte zero for Integer input", expectedZero, resultFromInteger);
        assertEquals("toByteZero should return Byte zero for Double input", expectedZero, resultFromDouble);
        assertEquals("toByteZero should return Byte zero for arbitrary Object input", expectedZero, resultFromObject);

        // Additionally verify that the returned instance is the same as the constant (if the implementation uses a shared constant)
        assertThat("Returned instance should be the shared constant", resultFromNull, Matchers.sameInstance(expectedZero));

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

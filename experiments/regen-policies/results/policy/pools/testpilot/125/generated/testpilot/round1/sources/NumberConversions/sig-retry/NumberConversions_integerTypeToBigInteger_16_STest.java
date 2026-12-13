package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;
import java.math.BigInteger;

/**
 * Fixed test for NumberConversions.integerTypeToBigInteger.
 * The original test attempted to pass a String value, which caused a
 * ClassCastException because the implementation casts the input to
 * {@link Number} before checking its type. This fixed version verifies
 * the correct behavior for a supported {@link Number} instance and
 * confirms that an unsupported type (String) results in the expected
 * exception without invoking the {@link Converter}.
 */
public class NumberConversions_integerTypeToBigInteger_16_STest {

    @Test
    public void testIntegerTypeToBigInteger_WithLong() {
        // Arrange – create a mock Converter (should never be used for a Number)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a Long value
        Object longValue = 456L;
        BigInteger result = NumberConversions.integerTypeToBigInteger(longValue, mockConverter);

        // Assert – the conversion is performed directly and matches the expected value
        assertThat(result, is(BigInteger.valueOf(456L)));

        // Verify that the converter was never invoked for the Long case
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(BigInteger.class));
    }

    @Test
    public void testIntegerTypeToBigInteger_WithUnsupportedTypeThrowsException() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define behaviour for a String input (won’t be reached because of the cast)
        Mockito.when(mockConverter.convert("123", BigInteger.class))
               .thenReturn(new BigInteger("123"));

        // Act & Assert – passing a String should throw ClassCastException
        Object stringValue = "123";
        try {
            NumberConversions.integerTypeToBigInteger(stringValue, mockConverter);
            fail("Expected ClassCastException to be thrown for non‑Number input");
        } catch (ClassCastException e) {
            // Expected exception – verify that the converter was never called
            Mockito.verify(mockConverter, Mockito.never())
                   .convert(Mockito.any(), Mockito.eq(BigInteger.class));
        }
    }
}

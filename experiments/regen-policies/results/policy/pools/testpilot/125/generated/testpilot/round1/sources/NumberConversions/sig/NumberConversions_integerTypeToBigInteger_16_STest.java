package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;
import java.math.BigInteger;

public class NumberConversions_integerTypeToBigInteger_16_STest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // Arrange – create a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // Define the mock behaviour for a String input
        Mockito.when(mockConverter.convert("123", BigInteger.class))
               .thenReturn(new BigInteger("123"));

        // Act & Assert – direct conversion for a Long (no delegation to the converter)
        Object longValue = 456L;
        BigInteger fromLong = NumberConversions.integerTypeToBigInteger(longValue, mockConverter);
        assertThat(fromLong, is(BigInteger.valueOf(456L)));
        // Verify that the converter was never invoked for the Long case
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.any(), Mockito.eq(BigInteger.class));

        // Act & Assert – conversion for a String (delegates to the converter)
        Object stringValue = "123";
        BigInteger fromString = NumberConversions.integerTypeToBigInteger(stringValue, mockConverter);
        assertThat(fromString, is(new BigInteger("123")));
        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("123", BigInteger.class);
    }
}

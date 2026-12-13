package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Object dummyInput = new Object();                     // the value we pass – its actual type is irrelevant for the mock
        Instant expectedInstant = Instant.parse("2023-01-01T12:34:56Z");
        BigInteger expectedBigInt = new BigInteger("12345678901234567890");

        // Create a mock Converter that will be used by LocalDateConversions
        Converter mockConverter = mock(Converter.class);

        // Stub the conversion from the dummy input to Instant
        when(mockConverter.convert(eq(dummyInput), eq(Instant.class))).thenReturn(expectedInstant);
        // Stub the conversion from the Instant to BigInteger (this is what InstantConversions.toBigInteger will delegate to)
        when(mockConverter.convert(eq(expectedInstant), eq(BigInteger.class))).thenReturn(expectedBigInt);

        // Act
        BigInteger actual = LocalDateConversions.toBigInteger(dummyInput, mockConverter);

        // Assert
        assertEquals("The BigInteger returned by toBigInteger should be the one supplied by the mock Converter",
                     expectedBigInt, actual);

        // Verify that the mock was used as expected
        verify(mockConverter).convert(eq(dummyInput), eq(Instant.class));
        verify(mockConverter).convert(eq(expectedInstant), eq(BigInteger.class));
        verifyNoMoreInteractions(mockConverter);
    }
}

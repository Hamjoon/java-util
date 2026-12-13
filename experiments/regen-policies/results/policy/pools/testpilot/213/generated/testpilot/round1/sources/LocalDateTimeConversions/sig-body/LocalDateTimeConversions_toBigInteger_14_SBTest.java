package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toBigInteger_14_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        LocalDateTime source = LocalDateTime.of(2020, 1, 2, 3, 4, 5);
        Instant instant = Instant.parse("2020-01-02T03:04:05Z");
        BigInteger expected = new BigInteger("123456789");

        // Mock the Converter that LocalDateTimeConversions will use internally
        Converter mockConverter = mock(Converter.class);

        // Stub conversion from LocalDateTime to Instant
        when(mockConverter.convert(source, Instant.class)).thenReturn(instant);
        // Stub conversion from Instant to BigInteger (via InstantConversions)
        when(mockConverter.convert(instant, BigInteger.class)).thenReturn(expected);

        // Act
        BigInteger actual = LocalDateTimeConversions.toBigInteger(source, mockConverter);

        // Assert
        assertEquals("The converted BigInteger should match the expected value", expected, actual);

        // Verify that the converter was used exactly as we expect
        verify(mockConverter, times(1)).convert(source, Instant.class);
        verify(mockConverter, times(1)).convert(instant, BigInteger.class);
        verifyNoMoreInteractions(mockConverter);
    }
}

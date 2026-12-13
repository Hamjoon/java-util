package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.Assert.assertEquals;

public class BigIntegerConversions_toInstant_13_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Positive nanoseconds example ----
        // Expected Instant: 2021‑06‑01T12:00:00.123456789Z
        Instant expectedPositive = Instant.ofEpochSecond(1622548800L, 123_456_789);
        BigInteger nanosecondsPositive = BigInteger.valueOf(expectedPositive.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(expectedPositive.getNano()));

        // Act
        Instant actualPositive = BigIntegerConversions.toInstant(nanosecondsPositive, mockConverter);

        // Assert
        assertEquals("Positive nanoseconds conversion failed", expectedPositive, actualPositive);

        // ---- Negative nanoseconds example ----
        // Expected Instant: 1969‑12‑31T23:59:50.250000000Z (i.e., -10 seconds + 250 ms)
        Instant expectedNegative = Instant.ofEpochSecond(-10L, 250_000_000);
        BigInteger nanosecondsNegative = BigInteger.valueOf(expectedNegative.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(expectedNegative.getNano()));

        // Act
        Instant actualNegative = BigIntegerConversions.toInstant(nanosecondsNegative, mockConverter);

        // Assert
        assertEquals("Negative nanoseconds conversion failed", expectedNegative, actualNegative);

        // Verify that the Converter argument was never touched
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

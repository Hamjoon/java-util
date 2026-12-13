package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetTime;
import java.time.ZoneId;

/**
 * Fixed test for {@link BigIntegerConversions#toOffsetTime(BigInteger, Converter)}.
 *
 * The original test used a deep‑stubbed {@code Converter} which caused Mockito to try to mock
 * {@code java.time.ZoneId}.  {@code ZoneId} is a sealed abstract class and cannot be mocked,
 * resulting in a {@code MockitoException}.  The fix creates a regular mock for {@code Converter}
 * and a separate mock for the {@code Options} object returned by {@code Converter#getOptions()}.
 * The {@code Options} mock returns a real {@code ZoneId} instance, avoiding any attempt to mock
 * {@code ZoneId} itself.
 */
public class BigIntegerConversions_toOffsetTime_11_SBTest {

    @Test
    public void testToOffsetTime() {
        // -----------------------------------------------------------------
        // Arrange – a positive nanosecond value that maps to 1 second + 500 ms
        BigInteger positive = BigInteger.valueOf(1_500_000_000L);

        // Create a mock Converter and a mock Options that returns a real ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act – successful conversion
        OffsetTime result = BigIntegerConversions.toOffsetTime(positive, converter);

        // Assert – result matches the expected OffsetTime
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochSecond(1, 500_000_000L), ZoneId.of("UTC"));
        assertEquals(expected, result);

        // -----------------------------------------------------------------
        // Arrange – a negative value should cause an IllegalArgumentException
        BigInteger negative = BigInteger.valueOf(-1L);

        // Act & Assert – verify exception and its message
        try {
            BigIntegerConversions.toOffsetTime(negative, converter);
            fail("Expected IllegalArgumentException for negative input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(
                            "Input value [-1] for conversion to LocalTime must be >= 0 && <= 86399999999999"));
        }
    }
}

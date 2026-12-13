package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetTime;
import java.time.ZoneId;

public class BigIntegerConversions_toOffsetTime_11_SBTest {

    @Test
    public void testToOffsetTime() {
        // Arrange – a positive nanosecond value that maps to 1 second + 500 ms
        BigInteger positive = BigInteger.valueOf(1_500_000_000L);
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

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
                    Matchers.containsString("Input value [-1] for conversion to LocalTime must be >= 0 && <= 86399999999999"));
        }
    }
}

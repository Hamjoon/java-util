package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.OffsetTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetTimeConversions#toBigInteger(Object, Converter)}.
 */
public class OffsetTimeConversions_toBigInteger_6_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a known OffsetTime instance
        OffsetTime offsetTime = OffsetTime.of(
                12,                     // hour
                34,                     // minute
                56,                     // second
                789_123_456,            // nanosecond
                ZoneOffset.ofHoursMinutes(2, 30) // +02:30 offset
        );

        // Compute the expected Instant (epoch date 1970‑01‑01) manually
        // UTC instant = offsetTime at 1970‑01‑01 minus the offset
        // Equivalent to: offsetTime.atDate(LocalDate.of(1970,1,1)).toInstant()
        long expectedEpochSecond = offsetTime.atDate(LocalDate.of(1970, 1, 1)).toInstant().getEpochSecond();
        int expectedNano = offsetTime.atDate(LocalDate.of(1970, 1, 1)).toInstant().getNano();

        // Expected BigInteger = epochSecond * 1_000_000_000 + nano
        BigInteger expected = BigInteger.valueOf(expectedEpochSecond)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(expectedNano));

        // Mock a Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigInteger actual = OffsetTimeConversions.toBigInteger(offsetTime, mockConverter);

        // Assert: the result matches the manually calculated value
        assertEquals("BigInteger conversion of OffsetTime is incorrect", expected, actual);
    }
}

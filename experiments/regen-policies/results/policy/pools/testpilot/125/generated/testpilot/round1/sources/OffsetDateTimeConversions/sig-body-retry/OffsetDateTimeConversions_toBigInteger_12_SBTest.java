package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class OffsetDateTimeConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known OffsetDateTime instance
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2020, 1, 2,   // year, month, day
                3, 4, 5,      // hour, minute, second
                0,            // nanosecond
                ZoneOffset.UTC);

        // A mock Converter – the conversion path for OffsetDateTime does not require any
        // interaction with the Converter, but we provide one to satisfy the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(offsetDateTime, converter);

        // Assert: the result should be the epoch‑nanosecond value of the underlying Instant,
        // represented as a BigInteger.
        BigInteger expected = BigInteger.valueOf(offsetDateTime.toInstant().getEpochSecond())
                                         .multiply(BigInteger.valueOf(1_000_000_000L));
        assertEquals(expected, actual);
    }
}

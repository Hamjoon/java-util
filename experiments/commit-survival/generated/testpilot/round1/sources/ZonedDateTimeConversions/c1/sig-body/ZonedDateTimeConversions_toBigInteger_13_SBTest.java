package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.Instant;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 5, 4,               // year, month, day
                12, 34, 56, 123_456_789, // hour, minute, second, nano
                ZoneOffset.UTC);

        // Expected BigInteger: nanoseconds since the epoch
        Instant instant = zdt.toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));

        // Act: invoke the conversion method
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, null);

        // Assert: the result matches the expected nanosecond count
        assertEquals("BigInteger conversion of ZonedDateTime should match nanoseconds since epoch",
                expected, actual);
    }
}

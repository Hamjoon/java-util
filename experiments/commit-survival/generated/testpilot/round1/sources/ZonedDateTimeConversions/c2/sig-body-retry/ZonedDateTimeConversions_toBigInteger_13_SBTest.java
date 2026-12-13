package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;
import java.math.BigInteger;

/**
 * Tests for {@link ZonedDateTimeConversions#toBigInteger(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known ZonedDateTime (UTC) whose epoch nanosecond we can calculate.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 0, ZoneId.of("UTC"));
        Instant instant = zdt.toInstant();                     // the underlying instant

        // The conversion method returns the number of nanoseconds since the epoch.
        // Compute the expected value: epoch seconds * 1_000_000_000 + nanos part.
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                                         .multiply(BigInteger.valueOf(1_000_000_000L))
                                         .add(BigInteger.valueOf(instant.getNano()));

        // Act: invoke the conversion method under test.
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, null);

        // Assert: the result matches the expected epoch‑nanosecond based BigInteger.
        assertEquals("The BigInteger conversion of ZonedDateTime should equal its epoch nanoseconds",
                     expected, actual);
    }
}

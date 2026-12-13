package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import static org.junit.Assert.*;

public class LocalDateTimeConversions_toBigInteger_14_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known LocalDateTime instance
        LocalDateTime ldt = LocalDateTime.of(2020, 1, 2, 3, 4, 5);
        // Expected BigInteger is the epoch‑second value (UTC) of the LocalDateTime
        BigInteger expected = BigInteger.valueOf(ldt.toEpochSecond(ZoneOffset.UTC));

        // Act: convert using the method under test
        BigInteger actual = LocalDateTimeConversions.toBigInteger(ldt, null);

        // Assert: the conversion matches the expected epoch‑second value
        assertEquals("Conversion of LocalDateTime to BigInteger should match epoch seconds", expected, actual);

        // Additional sanity check: non‑LocalDateTime input should yield null
        assertNull("Non‑LocalDateTime input should return null", LocalDateTimeConversions.toBigInteger("not a date", null));
    }
}

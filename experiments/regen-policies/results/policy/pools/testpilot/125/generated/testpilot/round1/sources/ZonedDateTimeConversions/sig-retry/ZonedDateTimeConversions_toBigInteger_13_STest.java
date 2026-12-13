package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange: a known ZonedDateTime (2020-01-01T00:00:00Z)
        ZonedDateTime zdt = ZonedDateTime.of(2020, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);

        // Expected epoch nanoseconds as BigInteger (seconds * 1_000_000_000)
        BigInteger expected = BigInteger.valueOf(zdt.toInstant().getEpochSecond())
                                      .multiply(BigInteger.valueOf(1_000_000_000L));

        // Act: convert the ZonedDateTime
        BigInteger result = ZonedDateTimeConversions.toBigInteger(zdt, null);

        // Assert: the conversion yields the correct epoch‑nanoseconds value
        assertEquals("Conversion of ZonedDateTime to BigInteger should match epoch nanoseconds",
                     expected, result);

        // Act & Assert: passing an unsupported type should return null (per library contract)
        assertNull("Conversion of non‑ZonedDateTime should return null",
                   ZonedDateTimeConversions.toBigInteger("not a date", null));
    }
}

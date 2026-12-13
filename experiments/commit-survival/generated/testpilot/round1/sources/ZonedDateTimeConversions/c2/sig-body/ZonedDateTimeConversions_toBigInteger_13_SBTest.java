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
        // Arrange: a known ZonedDateTime (UTC) whose epoch second we can calculate.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 12, 30, 45, 0, ZoneId.of("UTC"));
        Instant instant = zdt.toInstant();                     // the underlying instant
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond());

        // Act: invoke the conversion method under test.
        BigInteger actual = ZonedDateTimeConversions.toBigInteger(zdt, null);

        // Assert: the result matches the expected epoch‑second based BigInteger.
        assertEquals("The BigInteger conversion of ZonedDateTime should equal its epoch second",
                     expected, actual);
    }
}

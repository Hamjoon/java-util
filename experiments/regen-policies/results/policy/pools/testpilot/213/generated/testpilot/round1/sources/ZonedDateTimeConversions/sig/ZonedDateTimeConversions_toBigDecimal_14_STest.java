package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known instant with seconds and nanoseconds
        long epochSecond = 1_609_459_200L;               // 2021‑01‑01T00:00:00Z
        int nano = 123_456_789;                         // 0.123456789 seconds
        Instant instant = Instant.ofEpochSecond(epochSecond, nano);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));

        // Act: convert the ZonedDateTime to BigDecimal
        BigDecimal result = ZonedDateTimeConversions.toBigDecimal(zdt, null);

        // Expected value: "1609459200.123456789"
        BigDecimal expected = new BigDecimal("1609459200.123456789");

        // Assert: the conversion yields the exact decimal representation
        assertNotNull("Result should not be null for a valid ZonedDateTime", result);
        assertEquals("BigDecimal conversion of ZonedDateTime is incorrect", expected, result);
    }
}

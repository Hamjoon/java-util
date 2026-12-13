package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.MathContext;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;

/**
 * Tests for {@link ZonedDateTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toBigDecimal_14_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a known ZonedDateTime in UTC with a non‑zero nanosecond component
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 17,               // year, month, day
                12, 34, 56,                // hour, minute, second
                123_456_789,               // nanosecond
                ZoneId.of("UTC"));         // zone

        // Expected BigDecimal: epoch seconds + fractional nanoseconds
        Instant instant = zdt.toInstant(); // the instant the conversion should use
        BigDecimal seconds = new BigDecimal(instant.getEpochSecond(), MathContext.DECIMAL128);
        BigDecimal nanos   = new BigDecimal(instant.getNano(), MathContext.DECIMAL128)
                                 .divide(new BigDecimal(1_000_000_000, MathContext.DECIMAL128),
                                         MathContext.DECIMAL128);
        BigDecimal expected = seconds.add(nanos, MathContext.DECIMAL128);

        // Act: invoke the method under test (converter argument is not needed for ZonedDateTime)
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, null);

        // Assert: the conversion matches the manually calculated value
        assertEquals("BigDecimal conversion of ZonedDateTime is incorrect", expected, actual);

        // Additional sanity check: converting the resulting Instant directly should give the same value
        BigDecimal direct = com.cedarsoftware.util.convert.InstantConversions.toBigDecimal(instant, null);
        assertEquals("Direct Instant conversion differs from ZonedDateTime conversion", direct, actual);
    }
}

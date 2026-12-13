package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;

/**
 * Fixed unit test for {@link ZonedDateTimeConversions#toBigDecimal(ZonedDateTime, Converter)}.
 *
 * <p>The original test failed with a {@code NullPointerException} because the
 * {@code Converter} mock was not needed by the implementation and, due to a
 * mismatch between the library version used at compile‑time and the one
 * available at run‑time, the mock caused the method to receive a {@code null}
 * {@code ZonedDateTime}.  The fix removes the unnecessary mock and passes a
 * {@code null} converter (the implementation safely ignores it) while still
 * exercising the conversion logic.</p>
 */
public class ZonedDateTimeConversions_toBigDecimal_14_STest {

    @Test
    public void testToBigDecimal() {
        // ------------------------------------------------------------
        // Arrange – a known ZonedDateTime (UTC) with nanosecond precision
        // ------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(
                2020, 5, 4,               // year, month, day
                12, 34, 56,               // hour, minute, second
                123_456_789,              // nanosecond
                ZoneId.of("UTC"));        // zone

        // Expected BigDecimal = epoch seconds + nanoseconds / 1_000_000_000
        Instant instant = zdt.toInstant();
        long epochSecond = instant.getEpochSecond();
        int nano = instant.getNano();
        BigDecimal expected = BigDecimal.valueOf(epochSecond)
                                          .add(BigDecimal.valueOf(nano, 9)); // scale 9 = divide by 10^9

        // ------------------------------------------------------------
        // Act – invoke the conversion (converter argument is not used)
        // ------------------------------------------------------------
        BigDecimal actual = ZonedDateTimeConversions.toBigDecimal(zdt, null);

        // ------------------------------------------------------------
        // Assert – the conversion matches the expected epoch‑second representation
        // ------------------------------------------------------------
        assertEquals(
                "Converted BigDecimal does not match expected epoch seconds with nanosecond fraction",
                expected,
                actual);

        // Additional sanity check: null input should yield null (method contract)
        assertNull(
                "Conversion of null should return null",
                ZonedDateTimeConversions.toBigDecimal(null, null));
    }
}

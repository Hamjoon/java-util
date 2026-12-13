package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link TimestampConversions#toBigDecimal(Object, Converter)}.
 */
public class TimestampConversions_toBigDecimal_2_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the method does not use it for the supported types)
        Converter converter = Mockito.mock(Converter.class);

        // A fixed point in time (epoch milliseconds)
        long epochMillis = 1_622_548_800_123L; // 2021‑06‑01T00:00:00.123Z

        // -----------------------------------------------------------------
        // 1. java.sql.Timestamp
        // -----------------------------------------------------------------
        Timestamp ts = new Timestamp(epochMillis);
        // Timestamp also carries the nanosecond part, so the conversion yields seconds
        // with a 9‑digit fractional part.
        BigDecimal fromTimestamp = TimestampConversions.toBigDecimal(ts, converter);
        BigDecimal expectedTimestamp = new BigDecimal("1622548800.123000000");
        assertEquals("Timestamp should be converted to seconds with nanosecond precision",
                expectedTimestamp, fromTimestamp);

        // -----------------------------------------------------------------
        // 2. java.util.Date
        // -----------------------------------------------------------------
        Date date = new Date(epochMillis);
        // Date only has millisecond precision, therefore the conversion yields seconds
        // with a 3‑digit fractional part.
        BigDecimal fromDate = TimestampConversions.toBigDecimal(date, converter);
        BigDecimal expectedDate = new BigDecimal("1622548800.123");
        assertEquals("Date should be converted to seconds with millisecond precision",
                expectedDate, fromDate);

        // -----------------------------------------------------------------
        // 3. java.time.Instant
        // -----------------------------------------------------------------
        Instant instant = Instant.ofEpochMilli(epochMillis);
        // Instant created from epoch‑millis carries the same nanosecond fraction as the
        // original Timestamp, so the result mirrors the Timestamp conversion.
        BigDecimal fromInstant = TimestampConversions.toBigDecimal(instant, converter);
        BigDecimal expectedInstant = new BigDecimal("1622548800.123000000");
        assertEquals("Instant should be converted to seconds with nanosecond precision",
                expectedInstant, fromInstant);
    }
}

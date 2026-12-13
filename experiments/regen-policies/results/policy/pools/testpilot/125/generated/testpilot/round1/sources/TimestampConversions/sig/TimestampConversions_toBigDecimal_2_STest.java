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

        // 1. java.sql.Timestamp
        Timestamp ts = new Timestamp(epochMillis);
        BigDecimal fromTimestamp = TimestampConversions.toBigDecimal(ts, converter);
        assertEquals("Timestamp should be converted to its epoch‑millis as BigDecimal",
                BigDecimal.valueOf(epochMillis), fromTimestamp);

        // 2. java.util.Date
        Date date = new Date(epochMillis);
        BigDecimal fromDate = TimestampConversions.toBigDecimal(date, converter);
        assertEquals("Date should be converted to its epoch‑millis as BigDecimal",
                BigDecimal.valueOf(epochMillis), fromDate);

        // 3. java.time.Instant
        Instant instant = Instant.ofEpochMilli(epochMillis);
        BigDecimal fromInstant = TimestampConversions.toBigDecimal(instant, converter);
        assertEquals("Instant should be converted to its epoch‑millis as BigDecimal",
                BigDecimal.valueOf(epochMillis), fromInstant);
    }
}

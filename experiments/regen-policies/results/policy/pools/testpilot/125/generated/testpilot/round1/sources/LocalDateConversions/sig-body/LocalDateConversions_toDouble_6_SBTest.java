package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link LocalDateConversions#toDouble(Object, Converter)}.
 */
public class LocalDateConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Known epoch second value
        long epochSeconds = 1_622_548_800L; // 2021-06-01T00:00:00Z

        // 1. Pass an Instant directly
        Instant instant = Instant.ofEpochSecond(epochSeconds);
        double fromInstant = LocalDateConversions.toDouble(instant, null);
        assertEquals((double) epochSeconds, fromInstant, 0.000001);

        // 2. Pass a java.util.Date (which stores milliseconds)
        Date date = new Date(epochSeconds * 1000);
        double fromDate = LocalDateConversions.toDouble(date, null);
        assertEquals((double) epochSeconds, fromDate, 0.000001);

        // 3. Pass a LocalDateTime (treated as UTC)
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        double fromLdt = LocalDateConversions.toDouble(ldt, null);
        assertEquals((double) epochSeconds, fromLdt, 0.000001);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;

import org.mockito.Mockito;

/**
 * Tests for {@link TimestampConversions#toYearMonth(Object, Converter)}.
 */
public class TimestampConversions_toYearMonth_12_SBTest {

    /** Minimal Options interface needed for the test – the real Options class is not on the class‑path. */
    private interface Options {
        ZoneId getZoneId();
    }

    @Test
    public void testToYearMonth() {
        // -------------------------------------------------
        // Scenario 1 – simple conversion using UTC zone
        // -------------------------------------------------
        Converter utcConverter = Mockito.mock(Converter.class);
        Options   utcOptions   = Mockito.mock(Options.class);
        Mockito.when(utcConverter.getOptions()).thenReturn(utcOptions);
        Mockito.when(utcOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        Timestamp tsUtc = Timestamp.valueOf("2023-05-15 10:30:00");
        YearMonth resultUtc = TimestampConversions.toYearMonth(tsUtc, utcConverter);
        assertEquals(YearMonth.of(2023, 5), resultUtc);

        // -------------------------------------------------
        // Scenario 2 – zone offset causes month rollover
        // -------------------------------------------------
        Converter tokyoConverter = Mockito.mock(Converter.class);
        Options   tokyoOptions   = Mockito.mock(Options.class);
        Mockito.when(tokyoConverter.getOptions()).thenReturn(tokyoOptions);
        Mockito.when(tokyoOptions.getZoneId()).thenReturn(ZoneId.of("Asia/Tokyo"));

        // 2023‑05‑31 23:30:00 UTC → 2023‑06‑01 08:30:00 in Tokyo (+9)
        Timestamp tsRollover = Timestamp.from(Instant.parse("2023-05-31T23:30:00Z"));
        YearMonth resultTokyo = TimestampConversions.toYearMonth(tsRollover, tokyoConverter);
        assertEquals(YearMonth.of(2023, 6), resultTokyo);
    }
}

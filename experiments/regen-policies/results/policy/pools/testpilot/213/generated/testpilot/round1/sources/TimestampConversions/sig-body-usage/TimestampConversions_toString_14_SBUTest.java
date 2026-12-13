package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimestampConversions_toString_14_SBUTest {

    @Test
    public void testToString() {
        // ---------- Millisecond precision (nanos % 1_000_000 == 0) ----------
        // Use a known epoch millisecond value
        long epochMillis = 1_622_548_800_123L; // 2021-06-01T12:00:00.123Z
        Timestamp tsMs = new Timestamp(epochMillis);
        // The default nanos for this constructor is 0, which is a multiple of 1_000_000
        String resultMs = TimestampConversions.toString(tsMs, null);

        DateTimeFormatter fmtMs = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expectedMs = fmtMs.format(tsMs.toInstant());

        assertEquals("Millisecond‑precision formatting failed", expectedMs, resultMs);

        // ---------- Nanosecond precision (nanos % 1_000_000 != 0) ----------
        Timestamp tsNs = new Timestamp(epochMillis);
        // Set a nanosecond value that is NOT a whole multiple of 1_000_000
        tsNs.setNanos(123_456_789); // 0.123456789 seconds
        String resultNs = TimestampConversions.toString(tsNs, null);

        DateTimeFormatter fmtNs = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSSSS'Z'")
                .withZone(ZoneOffset.UTC);
        String expectedNs = fmtNs.format(tsNs.toInstant());

        assertEquals("Nanosecond‑precision formatting failed", expectedNs, resultNs);
    }
}

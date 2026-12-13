package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class ZonedDateTimeConversions_toDate_12_SBTest {

    @Test
    public void testToDateFromZonedDateTime() {
        // 1. Convert a ZonedDateTime (UTC) to Date – the epoch milliseconds must match.
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        Date expected = Date.from(zdt.toInstant());

        Date actual = ZonedDateTimeConversions.toDate(zdt, null);
        assertEquals("Date created from ZonedDateTime should match the instant", expected, actual);
    }

    @Test
    public void testToDateFromEpochMillisViaZonedDateTime() {
        // 2. Convert a ZonedDateTime that represents an instant defined by epoch milliseconds.
        long epochMillis = 1_600_000_000_000L; // an arbitrary timestamp
        ZonedDateTime zdtFromMillis = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        Date expected = new Date(epochMillis);

        Date actual = ZonedDateTimeConversions.toDate(zdtFromMillis, null);
        assertEquals("Date created from ZonedDateTime (derived from epoch millis) should match", expected, actual);
    }
}

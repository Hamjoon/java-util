package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Tests for {@link InstantConversions#toSqlDate(Object, Converter)}.
 */
public class InstantConversions_toSqlDate_8_STest {

    @Test
    public void testToSqlDate() {
        // A known epoch millisecond value (2021‑06‑01T00:00:00Z)
        long epochMs = 1622505600000L;

        // 1. Convert from java.time.Instant
        Instant instant = Instant.ofEpochMilli(epochMs);
        Date sqlDateFromInstant = InstantConversions.toSqlDate(instant, null);
        assertEquals(new Date(epochMs), sqlDateFromInstant);

        // 2. Convert from java.util.Date (same instant) – convert to Instant first
        java.util.Date utilDate = new java.util.Date(epochMs);
        Date sqlDateFromUtil = InstantConversions.toSqlDate(utilDate.toInstant(), null);
        assertEquals(new Date(epochMs), sqlDateFromUtil);

        // 3. Convert from java.time.LocalDate
        LocalDate localDate = LocalDate.of(2021, 6, 1);
        Date expectedFromLocal = Date.valueOf(localDate);
        Date sqlDateFromLocal = InstantConversions.toSqlDate(localDate, null);
        assertEquals(expectedFromLocal, sqlDateFromLocal);
    }
}

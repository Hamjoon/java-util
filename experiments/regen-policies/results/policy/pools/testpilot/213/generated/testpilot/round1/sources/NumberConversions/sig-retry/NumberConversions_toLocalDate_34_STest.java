package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_34_STest {

    @Test
    public void testToLocalDateFromNumber() {
        // -------------------------------------------------
        // 1. Convert a Number representing the epoch day – the
        //    conversion should yield the correct LocalDate.
        // -------------------------------------------------
        LocalDate expected = LocalDate.of(2023, 1, 15);
        Long epochDay = expected.toEpochDay();               // number of days since 1970‑01‑01
        LocalDate fromNumber = NumberConversions.toLocalDate(epochDay, null);
        assertEquals("Number (epoch day) should be converted to the correct LocalDate",
                     expected, fromNumber);
    }

    @Test
    public void testToLocalDateFromUtilDate() {
        // -------------------------------------------------
        // 2. Convert a java.util.Date – the instant is interpreted in the
        //    system default zone and the date part is extracted.
        // -------------------------------------------------
        LocalDate expected = LocalDate.of(2023, 1, 15);
        Instant instant = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date utilDate = Date.from(instant);
        LocalDate fromUtilDate = NumberConversions.toLocalDate(utilDate, null);
        assertEquals("java.util.Date should be converted to the correct LocalDate",
                     expected, fromUtilDate);
    }

    @Test
    public void testToLocalDateFromTimestamp() {
        // -------------------------------------------------
        // 3. Convert a java.sql.Timestamp – behaves like java.util.Date.
        // -------------------------------------------------
        LocalDate expected = LocalDate.of(2023, 1, 15);
        Instant instant = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Timestamp sqlTimestamp = Timestamp.from(instant);
        LocalDate fromTimestamp = NumberConversions.toLocalDate(sqlTimestamp, null);
        assertEquals("java.sql.Timestamp should be converted to the correct LocalDate",
                     expected, fromTimestamp);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Tests for {@link TimestampConversions#toSqlDate(Object, Converter)}.
 */
public class TimestampConversions_toSqlDate_9_STest {

    @Test
    public void testToSqlDate() {
        // a mock Converter – the implementation of toSqlDate does not need it for the
        // types we are exercising, but we provide it to satisfy the method signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date → java.sql.Date (exact millisecond value should be preserved)
        java.util.Date utilDate = new java.util.Date(1622548800000L); // 2021‑06‑01T12:00:00Z
        Date sqlFromUtil = TimestampConversions.toSqlDate(utilDate, mockConverter);
        assertEquals("SQL Date from java.util.Date should keep the same epoch ms",
                utilDate.getTime(), sqlFromUtil.getTime());

        // 2. java.time.LocalDate → java.sql.Date (midnight of that day in the default zone)
        LocalDate localDate = LocalDate.of(2021, 6, 1);
        Date sqlFromLocal = TimestampConversions.toSqlDate(localDate, mockConverter);
        long expectedLocalMs = localDate.toEpochDay() * 86_400_000L; // days → ms
        assertEquals("SQL Date from LocalDate should represent midnight of that day",
                expectedLocalMs, sqlFromLocal.getTime());

        // 3. java.time.Instant → java.sql.Date (exact instant value)
        Instant instant = Instant.ofEpochMilli(1622548800123L);
        Date sqlFromInstant = TimestampConversions.toSqlDate(instant, mockConverter);
        assertEquals("SQL Date from Instant should keep the same epoch ms",
                instant.toEpochMilli(), sqlFromInstant.getTime());

        // 4. String (ISO‑8601 date) → java.sql.Date
        String isoDate = "2021-06-01";
        Date sqlFromString = TimestampConversions.toSqlDate(isoDate, mockConverter);
        assertEquals("SQL Date from ISO‑8601 String should equal the LocalDate conversion",
                expectedLocalMs, sqlFromString.getTime());

        // Verify that the mock Converter was never consulted – the conversion logic
        // should be self‑contained for the tested inputs.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

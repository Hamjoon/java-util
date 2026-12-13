package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.sql.Date;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link OffsetDateTimeConversions#toSqlDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toSqlDate_12_STest {

    /**
     * A very small stub of {@link Converter} that supplies an empty options map.
     * This is sufficient for the {@code toSqlDate} method which only calls
     * {@code getOptions()} on the supplied converter.
     */
    private static class DummyConverter extends Converter {
        @Override
        public Map<String, Object> getOptions() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testToSqlDate() {
        // ----- 1. Convert an OffsetDateTime -----
        OffsetDateTime odt = OffsetDateTime.of(2023, 1, 15, 10, 20, 30, 0, ZoneOffset.ofHours(2));
        Converter dummy = new DummyConverter();

        Date sqlDateFromOdt = OffsetDateTimeConversions.toSqlDate(odt, dummy);
        assertNotNull("Result should not be null for OffsetDateTime input", sqlDateFromOdt);
        // java.sql.Date stores only the date part, so the expected value is 2023‑01‑15
        Date expectedDate = Date.valueOf(LocalDate.of(2023, 1, 15));
        assertEquals("SQL Date derived from OffsetDateTime is incorrect", expectedDate, sqlDateFromOdt);

        // ----- 2. Convert a java.util.Date (same instant) -----
        java.util.Date utilDate = new java.util.Date(odt.toInstant().toEpochMilli());
        Date sqlDateFromUtil = OffsetDateTimeConversions.toSqlDate(utilDate, dummy);
        assertNotNull("Result should not be null for java.util.Date input", sqlDateFromUtil);
        assertEquals("SQL Date derived from java.util.Date is incorrect", expectedDate, sqlDateFromUtil);

        // ----- 3. Convert a java.sql.Timestamp (contains time) -----
        java.sql.Timestamp timestamp = new java.sql.Timestamp(odt.toInstant().toEpochMilli());
        Date sqlDateFromTimestamp = OffsetDateTimeConversions.toSqlDate(timestamp, dummy);
        assertNotNull("Result should not be null for java.sql.Timestamp input", sqlDateFromTimestamp);
        assertEquals("SQL Date derived from Timestamp is incorrect", expectedDate, sqlDateFromTimestamp);

        // ----- 4. Null handling -----
        assertNull("Null input should return null", OffsetDateTimeConversions.toSqlDate(null, dummy));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.util.Date;
import java.sql.SQLException;
import java.sql.*;

public class DateConversions_toInstant_9_SBTest {

    @Test
    public void testToInstant() {
        // Prepare a known epoch millisecond value
        long epochMillis = 1_622_548_800_000L; // 2021-06-01T12:00:00Z

        // 1) java.util.Date branch
        Date utilDate = new Date(epochMillis);
        Instant expected = Instant.ofEpochMilli(epochMillis);
        Instant actualUtil = DateConversions.toInstant(utilDate, null);
        assertEquals("Instant from java.util.Date should match expected", expected, actualUtil);

        // 2) java.sql.Date branch
        java.sql.Date sqlDate = new java.sql.Date(epochMillis);
        Instant actualSql = DateConversions.toInstant(sqlDate, null);
        assertEquals("Instant from java.sql.Date should match expected", expected, actualSql);

        // 3) Verify that a non‑Date object causes a ClassCastException
        Object notADate = new Object();
        try {
            DateConversions.toInstant(notADate, null);
            fail("Expected ClassCastException when passing a non‑Date object");
        } catch (ClassCastException e) {
            // expected path
        }
    }
}

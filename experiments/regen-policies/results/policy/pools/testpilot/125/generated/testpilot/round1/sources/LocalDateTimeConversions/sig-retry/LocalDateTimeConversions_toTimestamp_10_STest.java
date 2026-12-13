package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toTimestamp_10_STest {

    @Test
    public void testToTimestamp() {
        // 1️⃣ Convert from a LocalDateTime created from epoch milliseconds – the most basic supported type.
        long epochMillis = 1_609_459_200_123L; // 2021‑01‑01T00:00:00.123Z
        LocalDateTime ldt = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);
        Timestamp fromLdt = LocalDateTimeConversions.toTimestamp(ldt, null);
        assertNotNull("Conversion from LocalDateTime returned null", fromLdt);
        assertEquals("Timestamp from LocalDateTime does not match expected epoch millis",
                epochMillis, fromLdt.getTime());

        // 2️⃣ Convert from a java.util.Date – should preserve the same instant.
        Date date = new Date(epochMillis);
        Timestamp fromDate = LocalDateTimeConversions.toTimestamp(date, null);
        assertNotNull("Conversion from Date returned null", fromDate);
        assertEquals("Timestamp from Date does not match expected epoch millis",
                epochMillis, fromDate.getTime());

        // 3️⃣ Convert from an existing java.sql.Timestamp – the method should return the same instance.
        Timestamp original = new Timestamp(epochMillis);
        Timestamp fromTimestamp = LocalDateTimeConversions.toTimestamp(original, null);
        assertNotNull("Conversion from Timestamp returned null", fromTimestamp);
        // The conversion may return the same object or an equal one; we accept either.
        assertTrue("Conversion from Timestamp should return the same instance or an equal Timestamp",
                original == fromTimestamp || original.equals(fromTimestamp));
        assertEquals("Timestamp from Timestamp does not preserve epoch millis",
                epochMillis, fromTimestamp.getTime());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;
import java.time.*;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_14_SBTest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Convert from java.util.Date
        Date utilDate = new Date(1_672_576_496_789L); // 2023‑01‑01T12:34:56.789Z
        Timestamp tsFromUtilDate = Converter.convertToTimestamp(utilDate);
        assertEquals("Timestamp from java.util.Date should preserve epoch millis",
                utilDate.getTime(), tsFromUtilDate.getTime());

        // 2. Convert from java.sql.Date (date‑only, time set to 00:00:00 in the default zone)
        java.sql.Date sqlDate = new java.sql.Date(1_672_576_496_789L);
        Timestamp tsFromSqlDate = Converter.convertToTimestamp(sqlDate);
        // java.sql.Date represents only a date, so the expected instant is the start of that day
        long expectedSqlDateMillis = sqlDate.toLocalDate()
                                            .atStartOfDay(ZoneId.systemDefault())
                                            .toInstant()
                                            .toEpochMilli();
        assertEquals("Timestamp from java.sql.Date should represent the start of the day",
                expectedSqlDateMillis, tsFromSqlDate.getTime());

        // 3. Convert from a Long representing epoch milliseconds
        Long epochMillis = 1_672_576_496_789L;
        Timestamp tsFromLong = Converter.convertToTimestamp(epochMillis);
        assertEquals("Timestamp from Long should match the supplied epoch millis",
                epochMillis.longValue(), tsFromLong.getTime());

        // 4. Convert from an ISO‑8601 String
        String isoString = "2023-01-01T12:34:56.789Z";
        Timestamp tsFromString = Converter.convertToTimestamp(isoString);
        Instant instantFromString = Instant.parse(isoString);
        assertEquals("Timestamp from ISO‑8601 String should match parsed Instant",
                instantFromString.toEpochMilli(), tsFromString.getTime());

        // 5. Convert from java.time.LocalDateTime (using the system default zone)
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56, 789_000_000);
        Timestamp tsFromLdt = Converter.convertToTimestamp(ldt);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        assertEquals("Timestamp from LocalDateTime should reflect the same instant in the default zone",
                zdt.toInstant().toEpochMilli(), tsFromLdt.getTime());
    }
}

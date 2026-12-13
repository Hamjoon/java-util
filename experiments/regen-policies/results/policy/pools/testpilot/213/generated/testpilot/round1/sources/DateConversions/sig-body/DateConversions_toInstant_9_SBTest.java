package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Date;
import java.sql.Date as SqlDate; // alias to avoid name clash

public class DateConversions_toInstant_9_SBTest {

    @Test
    public void testToInstant() {
        // a fixed point in time (including milliseconds)
        long epochMillis = 1_622_548_800_123L; // 2021-06-01T12:00:00.123Z

        // java.util.Date branch
        Date utilDate = new Date(epochMillis);
        Instant instantFromUtil = DateConversions.toInstant(utilDate, null);
        assertEquals("Instant from java.util.Date should match the epoch millis",
                     Instant.ofEpochMilli(epochMillis), instantFromUtil);

        // java.sql.Date branch
        SqlDate sqlDate = new SqlDate(epochMillis);
        Instant instantFromSql = DateConversions.toInstant(sqlDate, null);
        assertEquals("Instant from java.sql.Date should match the epoch millis",
                     Instant.ofEpochMilli(epochMillis), instantFromSql);
    }
}

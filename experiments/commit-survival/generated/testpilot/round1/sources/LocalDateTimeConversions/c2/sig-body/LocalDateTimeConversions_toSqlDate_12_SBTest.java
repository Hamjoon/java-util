package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.sql.Date;
import java.util.Date as UtilDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toSqlDate_12_SBTest {

    @Test
    public void testToSqlDate() {
        // 2021‑06‑01T00:00:00Z in milliseconds since epoch
        long epochMillis = 1622548800000L;

        // 1️⃣ Pass a Long (autoboxed) – the conversion should simply wrap the value.
        Date sqlFromLong = LocalDateTimeConversions.toSqlDate(epochMillis, null);
        assertEquals("SQL Date created from a Long should retain the same epoch milliseconds",
                epochMillis, sqlFromLong.getTime());

        // 2️⃣ Pass a java.util.Date – the conversion should extract its time value.
        UtilDate utilDate = new UtilDate(epochMillis);
        Date sqlFromUtilDate = LocalDateTimeConversions.toSqlDate(utilDate, null);
        assertEquals("SQL Date created from java.util.Date should retain the same epoch milliseconds",
                epochMillis, sqlFromUtilDate.getTime());

        // 3️⃣ Pass a java.time.LocalDateTime – the conversion should use the system default zone.
        LocalDateTime ldt = LocalDateTime.of(2021, 6, 1, 0, 0);
        long expectedFromLdt = ldt.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        Date sqlFromLdt = LocalDateTimeConversions.toSqlDate(ldt, null);
        assertEquals("SQL Date created from LocalDateTime should match the expected epoch milliseconds",
                expectedFromLdt, sqlFromLdt.getTime());
    }
}

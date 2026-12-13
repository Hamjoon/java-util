package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.sql.Date as SqlDate; // alias to avoid name clash

public class NumberConversions_toSqlDate_30_SBTest {

    @Test
    public void testToSqlDate() {
        // epoch for 2021‑01‑01 00:00:00 UTC
        long epochMillis = 1609459200000L;

        // 1️⃣ java.util.Date input
        Date utilDate = new Date(epochMillis);
        java.sql.Date sqlFromUtil = NumberConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion from java.util.Date should not be null", sqlFromUtil);
        assertEquals("SQL Date should preserve the same epoch milliseconds",
                     epochMillis, sqlFromUtil.getTime());

        // 2️⃣ String containing the epoch milliseconds
        String epochString = Long.toString(epochMillis);
        java.sql.Date sqlFromString = NumberConversions.toSqlDate(epochString, null);
        assertNotNull("Conversion from String should not be null", sqlFromString);
        assertEquals("SQL Date from String should match the expected epoch",
                     epochMillis, sqlFromString.getTime());

        // 3️⃣ Long input
        Long epochLong = epochMillis;
        java.sql.Date sqlFromLong = NumberConversions.toSqlDate(epochLong, null);
        assertNotNull("Conversion from Long should not be null", sqlFromLong);
        assertEquals("SQL Date from Long should match the expected epoch",
                     epochMillis, sqlFromLong.getTime());

        // 4️⃣ Null input – the method is expected to return null for a null source
        assertNull("Conversion of null should return null", NumberConversions.toSqlDate(null, null));
    }
}

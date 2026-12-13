package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.sql.Date;
import java.time.Instant;
import java.util.Date as UtilDate;

public class BigDecimalConversions_toSqlDate_10_SBTest {

    @Test
    public void testToSqlDate() {
        // epoch milliseconds for 2021‑06‑01T00:00:00Z
        long epochMilli = 1622505600000L;

        // 1) Convert from a java.time.Instant
        Instant instant = Instant.ofEpochMilli(epochMilli);
        Date sqlDateFromInstant = BigDecimalConversions.toSqlDate(instant, null);
        assertEquals("SQL Date from Instant should match the original epoch millis",
                     epochMilli, sqlDateFromInstant.getTime());

        // 2) Convert from a java.util.Date
        UtilDate utilDate = new UtilDate(epochMilli);
        Date sqlDateFromUtilDate = BigDecimalConversions.toSqlDate(utilDate, null);
        assertEquals("SQL Date from java.util.Date should match the original epoch millis",
                     epochMilli, sqlDateFromUtilDate.getTime());
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Date;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // 1. OffsetDateTime representing the epoch – conversion should yield a java.sql.Date with time 0
        OffsetDateTime epochOdt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
        Date dateFromEpoch = OffsetDateTimeConversions.toSqlDate(epochOdt, null);
        assertEquals(0L, dateFromEpoch.getTime());

        // 2. Arbitrary OffsetDateTime – the conversion should use the epoch‑millis of the instant
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        Date dateFromOdt = OffsetDateTimeConversions.toSqlDate(odt, null);
        long expectedMillis = odt.toInstant().toEpochMilli();
        assertEquals(expectedMillis, dateFromOdt.getTime());
    }
}

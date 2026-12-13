package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.sql.Date;
import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // 1. Direct long value – should be wrapped unchanged in java.sql.Date
        Date dateFromLong = OffsetDateTimeConversions.toSqlDate(Long.valueOf(0L), null);
        assertEquals(0L, dateFromLong.getTime());

        // 2. OffsetDateTime – the conversion should use the epoch‑millis of the instant
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.UTC);
        Date dateFromOdt = OffsetDateTimeConversions.toSqlDate(odt, null);
        long expectedMillis = odt.toInstant().toEpochMilli();
        assertEquals(expectedMillis, dateFromOdt.getTime());
    }
}

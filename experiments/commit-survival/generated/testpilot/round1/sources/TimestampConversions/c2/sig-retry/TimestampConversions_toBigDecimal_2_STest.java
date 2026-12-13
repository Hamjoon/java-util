package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;
import java.util.TimeZone;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class TimestampConversions_toBigDecimal_2_STest {

    @Test
    public void testToBigDecimal() {
        // null input should return null
        assertNull(TimestampConversions.toBigDecimal(null, null));

        // java.sql.Timestamp conversion
        Timestamp ts = new Timestamp(1622548800000L); // 2021-06-01T12:00:00Z
        assertEquals(new BigDecimal(1622548800000L), TimestampConversions.toBigDecimal(ts, null));

        // java.util.Date conversion
        Date date = new Date(1622548801234L); // 2021-06-01T12:00:01.234Z
        assertEquals(new BigDecimal(1622548801234L), TimestampConversions.toBigDecimal(date, null));

        // java.time.Instant conversion
        Instant instant = Instant.ofEpochMilli(1622548805678L); // 2021-06-01T12:00:05.678Z
        assertEquals(new BigDecimal(1622548805678L), TimestampConversions.toBigDecimal(instant, null));

        // java.time.LocalDateTime conversion – ensure UTC is used for deterministic result
        TimeZone originalTZ = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            LocalDateTime ldt = LocalDateTime.ofEpochSecond(1622548800L, 0, ZoneOffset.UTC); // 2021-06-01T12:00:00
            BigDecimal expected = new BigDecimal(Instant.ofEpochSecond(1622548800L).toEpochMilli());
            assertEquals(expected, TimestampConversions.toBigDecimal(ldt, null));
        } finally {
            TimeZone.setDefault(originalTZ);
        }
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // a real Converter instance is required – the conversion utilities expect a non‑null
        // Converter so they can read options (even if we don’t set any)
        Converter converter = new Converter();

        // ----- LocalDateTime conversion (UTC) -----
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 10, 30, 45, 123_000_000);
        long expectedFromLdt = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        long actualFromLdt = LocalDateTimeConversions.toLong(ldt, converter);
        assertEquals("LocalDateTime should be converted to epoch millis using UTC",
                     expectedFromLdt, actualFromLdt);

        // ----- java.util.Date conversion -----
        long fixedEpoch = 1621072245123L; // arbitrary epoch milliseconds
        Date date = new Date(fixedEpoch);
        long actualFromDate = LocalDateTimeConversions.toLong(date, converter);
        assertEquals("Date.getTime() should be returned unchanged", fixedEpoch, actualFromDate);

        // ----- CompactLinkedMap conversion (year/month/day/etc.) -----
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("year",   2021);
        map.put("month",  5);
        map.put("day",    15);
        map.put("hour",   10);
        map.put("minute", 30);
        map.put("second", 45);
        map.put("nano",   123_000_000);
        long actualFromMap = LocalDateTimeConversions.toLong(map, converter);
        assertEquals("Map with date‑time fields should be converted to the same epoch millis as the LocalDateTime",
                     expectedFromLdt, actualFromMap);
    }
}

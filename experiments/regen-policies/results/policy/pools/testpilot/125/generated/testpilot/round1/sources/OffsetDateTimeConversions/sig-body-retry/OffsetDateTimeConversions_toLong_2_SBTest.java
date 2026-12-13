package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Date;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // 1. OffsetDateTime input
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.UTC);
        long expectedFromOdt = odt.toInstant().toEpochMilli();
        assertEquals(expectedFromOdt, OffsetDateTimeConversions.toLong(odt, converter));

        // 2. Instant input
        Instant instant = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        long expectedFromInstant = instant.toEpochMilli();
        assertEquals(expectedFromInstant, OffsetDateTimeConversions.toLong(instant, converter));

        // 3. java.util.Date input
        Date date = new Date(instant.toEpochMilli());
        long expectedFromDate = date.getTime();
        assertEquals(expectedFromDate, OffsetDateTimeConversions.toLong(date, converter));

        // 4. Long input (already epoch milli)
        Long epochMilli = 1_600_000_000_000L;
        assertEquals(epochMilli.longValue(), OffsetDateTimeConversions.toLong(epochMilli, converter));

        // 5. String input representing epoch milli
        String epochString = "1600000000000";
        assertEquals(Long.parseLong(epochString), OffsetDateTimeConversions.toLong(epochString, converter));
    }
}

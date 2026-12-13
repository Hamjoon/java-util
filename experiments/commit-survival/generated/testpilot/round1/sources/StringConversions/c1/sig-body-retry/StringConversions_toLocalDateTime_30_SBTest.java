package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a real Converter instance (the library’s default implementation)
        Converter converter = new Converter(new ConverterOptions());

        // 1. Input is already a LocalDateTime – should be returned unchanged
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 4, 12, 30, 15);
        assertEquals(ldt, StringConversions.toLocalDateTime(ldt, converter));

        // 2. Input is a ZonedDateTime – the LocalDateTime part should be extracted
        ZonedDateTime zdt = ZonedDateTime.of(ldt, ZoneId.of("UTC"));
        assertEquals(ldt, StringConversions.toLocalDateTime(zdt, converter));

        // 3. Input is an ISO‑8601 string – should be parsed to the same LocalDateTime
        String isoString = "2021-05-04T12:30:15";
        assertEquals(ldt, StringConversions.toLocalDateTime(isoString, converter));

        // 4. Input is a java.util.Date – conversion uses the system default zone,
        //    so we create the Date from the same zone to get an equal LocalDateTime
        Date date = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime fromDate = StringConversions.toLocalDateTime(date, converter);
        assertNotNull(fromDate);
        assertEquals(ldt, fromDate);

        // 5. Null input – should return null rather than throwing an exception
        assertNull(StringConversions.toLocalDateTime(null, converter));
    }
}

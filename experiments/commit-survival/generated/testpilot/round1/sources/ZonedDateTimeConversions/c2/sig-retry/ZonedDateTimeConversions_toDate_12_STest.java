package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;

public class ZonedDateTimeConversions_toDate_12_STest {

    @Test
    public void testToDate() {
        // Test conversion from ZonedDateTime to java.util.Date
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 123_000_000, ZoneId.of("UTC"));
        Date expected = Date.from(zdt.toInstant());

        // Use a real Converter instance instead of a mock
        Converter converter = new Converter();

        Date result = ZonedDateTimeConversions.toDate(zdt, converter);
        assertEquals("Converted Date should match the instant of the ZonedDateTime", expected, result);

        // Test that a null source returns null
        assertNull("Null source should result in null", ZonedDateTimeConversions.toDate(null, converter));
    }
}

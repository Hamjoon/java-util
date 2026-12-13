package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class ZonedDateTimeConversions_toString_15_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneId.of("UTC"));
        // The expected ISO‑8601 representation produced by DateTimeFormatter.ISO_DATE_TIME
        String expected = zdt.format(DateTimeFormatter.ISO_DATE_TIME);

        // Act: invoke the static conversion method (converter argument is not used)
        String result = ZonedDateTimeConversions.toString(zdt, (Converter) null);

        // Assert: the result matches the expected ISO string
        assertEquals("The ZonedDateTime should be formatted as ISO_DATE_TIME", expected, result);
    }
}

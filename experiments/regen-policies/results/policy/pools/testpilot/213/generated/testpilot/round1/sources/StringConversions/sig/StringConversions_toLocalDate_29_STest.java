package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link StringConversions#toLocalDate(Object, Converter)}.
 */
public class StringConversions_toLocalDate_29_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (the method under test does not need it for the cases we cover)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is already a LocalDate – should be returned unchanged
        LocalDate expected = LocalDate.of(2021, 5, 17);
        assertSame("LocalDate should be returned unchanged", expected,
                StringConversions.toLocalDate(expected, converter));

        // 2. java.util.Date – should be converted to the same LocalDate (date part only)
        Instant instant = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date utilDate = Date.from(instant);
        LocalDate fromUtilDate = StringConversions.toLocalDate(utilDate, converter);
        assertEquals("java.util.Date should convert to correct LocalDate", expected, fromUtilDate);

        // 3. java.sql.Timestamp – should be converted to the same LocalDate
        Timestamp timestamp = Timestamp.from(instant);
        LocalDate fromTimestamp = StringConversions.toLocalDate(timestamp, converter);
        assertEquals("java.sql.Timestamp should convert to correct LocalDate", expected, fromTimestamp);

        // 4. String in ISO‑8601 format – should be parsed to the correct LocalDate
        String isoString = "2021-05-17";
        LocalDate fromString = StringConversions.toLocalDate(isoString, converter);
        assertEquals("ISO‑8601 String should parse to correct LocalDate", expected, fromString);

        // 5. Null input – should return null (no conversion possible)
        assertNull("Null input should return null", StringConversions.toLocalDate(null, converter));
    }
}

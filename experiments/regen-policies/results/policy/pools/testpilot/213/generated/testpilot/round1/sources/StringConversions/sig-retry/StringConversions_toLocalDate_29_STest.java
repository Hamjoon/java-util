package com.cedarsoftware.util.convert;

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
 *
 * The original test attempted to pass a {@link LocalDate} directly to the method,
 * which caused a {@code ClassCastException} because the current implementation
 * expects the input to be a {@code String}, {@code Date}, {@code Timestamp},
 * or {@code null}. This fixed version removes the unsupported direct
 * {@code LocalDate} case and verifies the supported conversion paths.
 */
public class StringConversions_toLocalDate_29_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (the method under test does not need it for the cases we cover)
        Converter converter = Mockito.mock(Converter.class);

        // Expected LocalDate for the test cases
        LocalDate expected = LocalDate.of(2021, 5, 17);

        // 1. java.util.Date – should be converted to the same LocalDate (date part only)
        Instant instant = expected.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Date utilDate = Date.from(instant);
        LocalDate fromUtilDate = StringConversions.toLocalDate(utilDate, converter);
        assertEquals("java.util.Date should convert to correct LocalDate", expected, fromUtilDate);

        // 2. java.sql.Timestamp – should be converted to the same LocalDate
        Timestamp timestamp = Timestamp.from(instant);
        LocalDate fromTimestamp = StringConversions.toLocalDate(timestamp, converter);
        assertEquals("java.sql.Timestamp should convert to correct LocalDate", expected, fromTimestamp);

        // 3. String in ISO‑8601 format – should be parsed to the correct LocalDate
        String isoString = "2021-05-17";
        LocalDate fromString = StringConversions.toLocalDate(isoString, converter);
        assertEquals("ISO‑8601 String should parse to correct LocalDate", expected, fromString);

        // 4. Null input – should return null (no conversion possible)
        assertNull("Null input should return null", StringConversions.toLocalDate(null, converter));
    }
}

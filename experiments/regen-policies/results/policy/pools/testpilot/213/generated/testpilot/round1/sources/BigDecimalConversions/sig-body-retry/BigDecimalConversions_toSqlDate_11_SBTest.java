package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.sql.Date;

/**
 * Tests for {@link BigDecimalConversions#toSqlDate(Object, Converter)}.
 */
public class BigDecimalConversions_toSqlDate_11_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange: create a real Options instance with a known ZoneId (UTC)
        Options options = new Options();
        options.setZoneId(ZoneId.of("UTC"));

        // Mock only the Converter, returning the real Options instance.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Use an Instant that falls on a known calendar day when interpreted in UTC.
        // 1970‑01‑03T01:00:00Z -> LocalDate 1970‑01‑03
        Instant instant = Instant.ofEpochSecond(2 * 24 * 60 * 60 + 60 * 60); // 2 days + 1 hour after epoch

        // Act: convert the Instant to java.sql.Date via the method under test
        Date sqlDate = BigDecimalConversions.toSqlDate(instant, converter);

        // Assert: the resulting java.sql.Date should represent the LocalDate 1970‑01‑03
        Date expected = Date.valueOf(LocalDate.of(1970, 1, 3));
        assertEquals("The converted java.sql.Date does not match the expected LocalDate",
                     expected, sqlDate);
    }
}

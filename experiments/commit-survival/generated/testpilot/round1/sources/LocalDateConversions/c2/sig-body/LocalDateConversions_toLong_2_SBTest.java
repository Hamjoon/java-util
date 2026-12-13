package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateConversions#toLong(Object, Converter)}.
 */
public class LocalDateConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter that should never be invoked for the types we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date
        long epochMillis = 1_609_459_200_000L; // 2021‑01‑01T00:00:00Z
        Date date = new Date(epochMillis);
        long resultFromDate = LocalDateConversions.toLong(date, mockConverter);
        assertEquals("Date should be converted to its epoch milli value", epochMillis, resultFromDate);

        // 2. java.time.Instant
        Instant instant = Instant.ofEpochMilli(epochMillis);
        long resultFromInstant = LocalDateConversions.toLong(instant, mockConverter);
        assertEquals("Instant should be converted to its epoch milli value", epochMillis, resultFromInstant);

        // 3. java.time.LocalDateTime (treated as UTC)
        LocalDateTime ldt = LocalDateTime.of(2021, Month.JANUARY, 1, 0, 0, 0);
        long expectedFromLdt = ldt.toInstant(ZoneOffset.UTC).toEpochMilli();
        long resultFromLdt = LocalDateConversions.toLong(ldt, mockConverter);
        assertEquals("LocalDateTime should be interpreted as UTC and converted correctly",
                expectedFromLdt, resultFromLdt);

        // 4. java.time.LocalDate (treated as start of day UTC)
        LocalDate ld = LocalDate.of(2021, Month.JANUARY, 1);
        long expectedFromLd = ld.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
        long resultFromLd = LocalDateConversions.toLong(ld, mockConverter);
        assertEquals("LocalDate should be interpreted as start of day UTC and converted correctly",
                expectedFromLd, resultFromLd);
    }
}

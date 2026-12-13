package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import org.mockito.Mockito;

public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. ZonedDateTime (UTC) – should be converted to the same instant
        ZonedDateTime zdtUtc = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        Instant expectedFromZdt = zdtUtc.toInstant();
        Instant actualFromZdt = LocalDateConversions.toInstant(zdtUtc, mockConverter);
        assertEquals("Instant from ZonedDateTime UTC should match", expectedFromZdt, actualFromZdt);

        // 2. ZonedDateTime with a non‑UTC offset – conversion must preserve the exact point in time
        ZonedDateTime zdtOffset = ZonedDateTime.of(2023, 5, 10, 10, 30, 45, 0, ZoneId.of("America/New_York"));
        Instant expectedFromOffset = zdtOffset.toInstant();
        Instant actualFromOffset = LocalDateConversions.toInstant(zdtOffset, mockConverter);
        assertEquals("Instant from ZonedDateTime with offset should match", expectedFromOffset, actualFromOffset);

        // 3. java.util.Date – the instant should be the same as Date.toInstant()
        Date date = new Date(1_640_995_845_000L); // 2022‑01‑01T12:30:45Z
        Instant expectedFromDate = date.toInstant();
        Instant actualFromDate = LocalDateConversions.toInstant(date, mockConverter);
        assertEquals("Instant from java.util.Date should match", expectedFromDate, actualFromDate);
    }
}

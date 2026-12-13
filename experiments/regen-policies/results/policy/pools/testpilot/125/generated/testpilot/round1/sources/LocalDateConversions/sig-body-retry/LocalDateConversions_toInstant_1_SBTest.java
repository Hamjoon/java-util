package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. LocalDate – conversion should yield the start‑of‑day instant at UTC
        LocalDate localDate = LocalDate.of(2023, 5, 10);
        Instant expectedFromLocalDate = localDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant actualFromLocalDate = LocalDateConversions.toInstant(localDate, mockConverter);
        assertEquals("Instant from LocalDate should match start‑of‑day UTC", expectedFromLocalDate, actualFromLocalDate);

        // 2. java.util.Date – the instant should be the same as Date.toInstant()
        Date date = new Date(1_640_995_845_000L); // 2022‑01‑01T12:30:45Z
        Instant expectedFromDate = date.toInstant();
        Instant actualFromDate = LocalDateConversions.toInstant(date, mockConverter);
        assertEquals("Instant from java.util.Date should match", expectedFromDate, actualFromDate);
    }
}

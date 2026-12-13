package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toLocalDate_7_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (the current implementation of toLocalDate does not
        // require any interaction with the Converter for the types we test)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is already a LocalDate – should be returned unchanged
        LocalDate expected = LocalDate.of(2022, 5, 20);
        assertEquals("LocalDate input should be returned unchanged",
                expected,
                LocalDateTimeConversions.toLocalDate(expected, converter));

        // 2. Input is a LocalDateTime – the date part should be extracted
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 20, 15, 30, 45);
        assertEquals("LocalDateTime input should be converted to its date component",
                expected,
                LocalDateTimeConversions.toLocalDate(ldt, converter));

        // 3. Input is an OffsetDateTime – the date component in the same instant should be returned
        OffsetDateTime odt = OffsetDateTime.of(2022, 5, 20, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        assertEquals("OffsetDateTime input should be converted to its date component",
                expected,
                LocalDateTimeConversions.toLocalDate(odt, converter));
    }
}

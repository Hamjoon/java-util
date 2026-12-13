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
        // Arrange – a mock Converter. The current implementation of toLocalDate
        // first checks for a LocalDateTime, then for an OffsetDateTime, and finally
        // falls back to the supplied Converter for any other type.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Input is already a LocalDate – the method should delegate to the
        //    Converter, which we stub to simply return the same LocalDate.
        LocalDate expected = LocalDate.of(2022, 5, 20);
        Mockito.when(converter.convert(Mockito.eq(LocalDate.class), Mockito.eq(expected)))
               .thenReturn(expected);

        assertEquals("LocalDate input should be returned unchanged via the Converter",
                expected,
                LocalDateTimeConversions.toLocalDate(expected, converter));

        // 2. Input is a LocalDateTime – the date part should be extracted directly.
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 20, 15, 30, 45);
        assertEquals("LocalDateTime input should be converted to its date component",
                expected,
                LocalDateTimeConversions.toLocalDate(ldt, converter));

        // 3. Input is an OffsetDateTime – the date component in the same instant should be returned.
        OffsetDateTime odt = OffsetDateTime.of(2022, 5, 20, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        assertEquals("OffsetDateTime input should be converted to its date component",
                expected,
                LocalDateTimeConversions.toLocalDate(odt, converter));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class ZonedDateTimeConversions_toSqlDate_11_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2020, 5, 15, 13, 45, 30, 0, ZoneId.of("UTC"));
        // Expected java.sql.Date – the date part only (time truncated)
        Date expected = Date.valueOf(zdt.toLocalDate());

        // A mock Converter – the method under test does not use it for ZonedDateTime,
        // but the signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static conversion method
        Date actual = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);

        // Assert: compare only the date component (ignore any time‑of‑day information)
        LocalDate expectedLocalDate = expected.toLocalDate();
        LocalDate actualLocalDate   = actual.toLocalDate();

        assertEquals("The converted java.sql.Date should have the same date component as expected",
                     expectedLocalDate, actualLocalDate);
    }
}

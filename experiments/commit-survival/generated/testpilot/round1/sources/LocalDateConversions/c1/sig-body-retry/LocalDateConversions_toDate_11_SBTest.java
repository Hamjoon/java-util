package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // ---------------------------------------------------------------
        // 1️⃣  Pass a java.time.LocalDate – the conversion should produce a
        //     java.util.Date representing the start of that day in the
        //     system default time‑zone.
        // ---------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2021, 6, 1);               // 2021‑06‑01
        // Expected epoch milliseconds (start of day in the default zone)
        long expectedMillis = localDate.atStartOfDay(ZoneId.systemDefault())
                                       .toInstant()
                                       .toEpochMilli();

        // A mock Converter – required by the method signature but not used
        Converter converter = Mockito.mock(Converter.class);

        Date resultFromLocalDate = LocalDateConversions.toDate(localDate, converter);

        assertNotNull("Resulting Date must not be null", resultFromLocalDate);
        assertEquals("Date time should match the start‑of‑day instant of the LocalDate",
                expectedMillis, resultFromLocalDate.getTime());

        // ---------------------------------------------------------------
        // 2️⃣  Pass an existing java.util.Date – the conversion should produce
        //     a *new* Date instance with the same millisecond value.
        // ---------------------------------------------------------------
        Date inputDate = new Date(expectedMillis);
        Date resultFromDate = LocalDateConversions.toDate(inputDate, converter);

        assertNotNull("Resulting Date must not be null", resultFromDate);
        assertEquals("Date time should be preserved", expectedMillis, resultFromDate.getTime());
        assertNotSame("Result should be a new Date instance, not the original",
                inputDate, resultFromDate);
    }
}

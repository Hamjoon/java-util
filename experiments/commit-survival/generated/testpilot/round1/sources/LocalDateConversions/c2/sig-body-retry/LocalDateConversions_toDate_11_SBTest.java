package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.TimeZone;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // Make the test deterministic by fixing the default time‑zone to UTC.
        // -----------------------------------------------------------------
        TimeZone originalZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // -----------------------------------------------------------------
            // 1. Direct conversion when the source object is already a LocalDate.
            // -----------------------------------------------------------------
            LocalDate localDate = LocalDate.of(2021, 6, 1); // 2021‑06‑01
            Date expectedDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

            Converter dummyConverter = Mockito.mock(Converter.class); // not used in this path
            Date dateFromLocalDate = LocalDateConversions.toDate(localDate, dummyConverter);
            assertEquals("Date created from a LocalDate should match the expected epoch value",
                         expectedDate, dateFromLocalDate);

            // -----------------------------------------------------------------
            // 2. Conversion when the source object is a String that must be
            //    transformed to a LocalDate via the supplied Converter.
            // -----------------------------------------------------------------
            String dateString = "2021-06-01";
            Converter stringConverter = Mockito.mock(Converter.class);
            // Stub the converter so that it returns the expected LocalDate when asked
            when(stringConverter.convert(eq(dateString), eq(LocalDate.class))).thenReturn(localDate);

            Date dateFromString = LocalDateConversions.toDate(dateString, stringConverter);
            assertEquals("Date created from a String via Converter should match the expected epoch value",
                         expectedDate, dateFromString);

            // Verify that the converter was actually invoked with the correct arguments
            verify(stringConverter, times(1)).convert(eq(dateString), eq(LocalDate.class));
        } finally {
            // Restore the original default time‑zone to avoid side‑effects on other tests
            TimeZone.setDefault(originalZone);
        }
    }
}

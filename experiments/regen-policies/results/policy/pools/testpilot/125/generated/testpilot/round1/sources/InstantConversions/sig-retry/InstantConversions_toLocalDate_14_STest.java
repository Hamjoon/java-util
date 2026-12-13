package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link InstantConversions#toLocalDate(Object, Converter)}.
 */
public class InstantConversions_toLocalDate_14_STest {

    @Test
    public void testToLocalDate() {
        // ------------------------------------------------------------
        // 1) Direct conversion from java.util.Date (known type)
        // ------------------------------------------------------------
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();                         // clear all fields
        cal.set(2023, Calendar.JANUARY, 15); // 2023‑01‑15 00:00:00.000 UTC
        java.util.Date date = cal.getTime();

        LocalDate expectedFromDate = LocalDate.of(2023, 1, 15);
        LocalDate actualFromDate = InstantConversions.toLocalDate(date, null);

        assertEquals("Conversion from java.util.Date should yield the correct LocalDate",
                expectedFromDate, actualFromDate);

        // ------------------------------------------------------------
        // 2) Fallback conversion via supplied Converter (unknown type)
        // ------------------------------------------------------------
        // Create a mock Converter that will be asked to convert a String to LocalDate
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate fallbackDate = LocalDate.of(1999, 12, 31);
        // Note: Converter's signature is <T> T convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert("someString", LocalDate.class)).thenReturn(fallbackDate);

        LocalDate actualFromString = InstantConversions.toLocalDate("someString", mockConverter);

        assertEquals("When the source type is unknown, the supplied Converter should be used",
                fallbackDate, actualFromString);
        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert("someString", LocalDate.class);
    }
}

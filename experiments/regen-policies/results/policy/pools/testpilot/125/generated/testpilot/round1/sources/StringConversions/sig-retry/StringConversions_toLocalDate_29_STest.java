package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

public class StringConversions_toLocalDate_29_STest {

    @Test
    public void testToLocalDate() {
        // Create a mock Converter that safely handles the getOptions() call
        // and also provides a fallback conversion for the Integer case.
        Converter mockConverter = Mockito.mock(Converter.class);
        // getOptions() is called inside StringConversions; returning null is acceptable for the test.
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        // 1. Convert from a correctly formatted ISO‑8601 string
        LocalDate fromString = LocalDate.of(2023, 8, 15);
        assertEquals(fromString, StringConversions.toLocalDate("2023-08-15", mockConverter));

        // 2. Convert from a java.util.Date instance
        LocalDate fromDate = LocalDate.of(2022, 5, 10);
        Date date = Date.from(fromDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        assertEquals(fromDate, StringConversions.toLocalDate(date, mockConverter));

        // 3. Fallback to a supplied Converter for an unsupported type (e.g., Integer)
        LocalDate fallback = LocalDate.of(2000, 1, 1);
        Mockito.when(mockConverter.convert(Mockito.eq(5), Mockito.eq(LocalDate.class))).thenReturn(fallback);

        assertEquals(fallback, StringConversions.toLocalDate(5, mockConverter));
    }
}

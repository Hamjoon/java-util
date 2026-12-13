package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toLong(Object, Converter)}.
 */
public class DateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // 1. Direct conversion of a java.util.Date – should return the epoch milliseconds.
        java.util.Date date = new java.util.Date(1_620_000_000_000L); // 2021‑05‑03T00:00:00Z
        long fromDate = DateConversions.toLong(date, null);
        assertEquals("Date should be converted to its epoch millis", date.getTime(), fromDate);

        // 2. When the source object is not a known date type, the supplied Converter must be used.
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringValue = "9876543210";
        // The library asks the converter to convert the value to a Long.
        Mockito.when(mockConverter.convert(stringValue, Long.class)).thenReturn(Long.valueOf(9_876_543_210L));

        long fromString = DateConversions.toLong(stringValue, mockConverter);
        assertEquals("Converter should be invoked for unknown types", 9_876_543_210L, fromString);
    }
}

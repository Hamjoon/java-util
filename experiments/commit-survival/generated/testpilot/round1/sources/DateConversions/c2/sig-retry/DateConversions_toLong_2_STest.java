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
    public void testToLongWithDate() {
        // Direct conversion of a java.util.Date – should return the epoch milliseconds.
        java.util.Date date = new java.util.Date(1_620_000_000_000L); // 2021‑05‑03T00:00:00Z
        long fromDate = DateConversions.toLong(date, null);
        assertEquals("Date should be converted to its epoch millis", date.getTime(), fromDate);
    }

    @Test
    public void testToLongWithUnsupportedTypeThrowsClassCastException() {
        // When the source object is not a known date type, the current implementation
        // throws a ClassCastException before delegating to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringValue = "9876543210";

        try {
            DateConversions.toLong(stringValue, mockConverter);
            fail("Expected ClassCastException to be thrown for unsupported source type");
        } catch (ClassCastException e) {
            // Expected exception – the method attempts to cast the source to java.util.Date.
        }

        // Verify that the converter was never invoked because the cast fails first.
        Mockito.verifyNoInteractions(mockConverter);
    }
}

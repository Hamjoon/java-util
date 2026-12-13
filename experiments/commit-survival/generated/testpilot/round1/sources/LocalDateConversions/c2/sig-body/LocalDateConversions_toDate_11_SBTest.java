package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1. Direct conversion when the source object is already a Long.
        // -----------------------------------------------------------------
        long epochMillis = 1622505600000L; // 2021‑06‑01T00:00:00Z
        Converter dummyConverter = Mockito.mock(Converter.class); // not used in this path
        Date dateFromLong = LocalDateConversions.toDate(Long.valueOf(epochMillis), dummyConverter);
        assertEquals("Date created from a Long should match the epoch value", new Date(epochMillis), dateFromLong);

        // -----------------------------------------------------------------
        // 2. Conversion when the source object is a String that must be
        //    transformed to a Long via the supplied Converter.
        // -----------------------------------------------------------------
        String epochString = String.valueOf(epochMillis);
        Converter stringConverter = Mockito.mock(Converter.class);
        // Stub the converter so that it returns the expected long value when asked
        when(stringConverter.convert(eq(epochString), eq(Long.class))).thenReturn(epochMillis);

        Date dateFromString = LocalDateConversions.toDate(epochString, stringConverter);
        assertEquals("Date created from a String via Converter should match the epoch value",
                     new Date(epochMillis), dateFromString);

        // Verify that the converter was actually invoked with the correct arguments
        verify(stringConverter, times(1)).convert(eq(epochString), eq(Long.class));
    }
}

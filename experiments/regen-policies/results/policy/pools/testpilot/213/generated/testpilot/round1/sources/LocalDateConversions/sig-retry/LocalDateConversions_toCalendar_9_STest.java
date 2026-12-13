package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;

/**
 * Tests for {@link LocalDateConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateConversions_toCalendar_9_STest {

    @Test
    public void testToCalendar() {
        // ----- 1. Prepare a mock Converter with a non‑null options object -----
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        // The conversion routine uses the zone ID from the options; supply a sensible default.
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(converter.getOptions()).thenReturn(options);

        // ----- 2. Convert a LocalDate to a Calendar -----------------
        LocalDate localDate = LocalDate.of(2023, 5, 17); // 17‑May‑2023
        Calendar cal = LocalDateConversions.toCalendar(localDate, converter);

        // Verify the Calendar is correctly populated.
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Year should match", 2023, cal.get(Calendar.YEAR));
        // Calendar months are zero‑based; Calendar.MAY == 4.
        assertEquals("Month should match", Calendar.MAY, cal.get(Calendar.MONTH));
        assertEquals("Day of month should match", 17, cal.get(Calendar.DAY_OF_MONTH));

        // The conversion should clear the time fields (midnight).
        assertEquals("Hour of day should be cleared", 0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals("Minute should be cleared", 0, cal.get(Calendar.MINUTE));
        assertEquals("Second should be cleared", 0, cal.get(Calendar.SECOND));
        assertEquals("Millisecond should be cleared", 0, cal.get(Calendar.MILLISECOND));

        // Ensure the mock Converter was never invoked for the actual conversion.
        Mockito.verifyNoMoreInteractions(converter);
        Mockito.verifyNoInteractions(options);

        // ----- 3. Null input should yield null -----------------------
        Calendar nullCal = LocalDateConversions.toCalendar(null, converter);
        assertNull("Null input must return null", nullCal);
    }
}

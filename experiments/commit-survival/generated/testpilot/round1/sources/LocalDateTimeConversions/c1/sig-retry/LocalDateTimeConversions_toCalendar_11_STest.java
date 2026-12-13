package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toCalendar(Object, Converter)}.
 */
public class LocalDateTimeConversions_toCalendar_11_STest {

    @Test
    public void testToCalendar() {
        // -----------------------------------------------------------------
        // 1) Convert a java.time.LocalDateTime to a Calendar and verify fields
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 13, 45, 30, 123_000_000); // 123 ms

        // Mock a Converter that returns a non‑null ConverterOptions with a ZoneId.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        Calendar cal = LocalDateTimeConversions.toCalendar(ldt, mockConverter);
        assertNotNull("Resulting Calendar should not be null", cal);
        assertEquals(2023, cal.get(Calendar.YEAR));
        assertEquals(Calendar.MAY, cal.get(Calendar.MONTH));               // months are 0‑based
        assertEquals(15, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(13, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        assertEquals(123, cal.get(Calendar.MILLISECOND));

        // -----------------------------------------------------------------
        // 2) Pass an existing Calendar – the method should return the same instance
        // -----------------------------------------------------------------
        Calendar original = Calendar.getInstance();
        original.clear();
        original.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        original.set(Calendar.MILLISECOND, 0);

        Calendar returned = LocalDateTimeConversions.toCalendar(original, mockConverter);
        assertSame("When a Calendar is supplied, the same instance should be returned",
                   original, returned);
    }
}

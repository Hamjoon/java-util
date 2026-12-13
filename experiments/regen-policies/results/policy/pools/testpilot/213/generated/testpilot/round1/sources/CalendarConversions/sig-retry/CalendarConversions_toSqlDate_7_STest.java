package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

/**
 * Tests for {@link CalendarConversions#toSqlDate(Object, Converter)}.
 */
public class CalendarConversions_toSqlDate_7_STest {

    @Test
    public void testToSqlDate() {
        // ----- 1. Convert a Calendar instance -----
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        // Set a known instant: 2022‑12‑31 23:59:59.000 UTC
        cal.set(2022, Calendar.DECEMBER, 31, 23, 59, 59);
        cal.set(Calendar.MILLISECOND, 0);

        // Mock a Converter – the implementation of toSqlDate accesses
        // converter.getOptions().getZoneId(), so we must stub those calls.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Returning null is acceptable – the conversion code treats a null ZoneId as the default.
        Mockito.when(mockOptions.getZoneId()).thenReturn(null);
        // If the implementation expects a non‑null ZoneId, you can return ZoneId.systemDefault():
        // Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        Date sqlDateFromCal = CalendarConversions.toSqlDate(cal, mockConverter);
        Date expectedFromCal = new Date(cal.getTimeInMillis());

        // The conversion should preserve the exact date (time part is kept in the underlying value).
        assertEquals("SQL Date derived from Calendar does not match expected value",
                     expectedFromCal, sqlDateFromCal);

        // ----- 2. Pass an already‑SQL‑Date instance -----
        Date originalSqlDate = new Date(123_456_789L);
        Date sqlDateFromSql = CalendarConversions.toSqlDate(originalSqlDate, mockConverter);

        // The method should return an equal SQL Date (implementation may return the same instance or a new one).
        assertEquals("SQL Date passed through should be unchanged",
                     originalSqlDate, sqlDateFromSql);
    }
}

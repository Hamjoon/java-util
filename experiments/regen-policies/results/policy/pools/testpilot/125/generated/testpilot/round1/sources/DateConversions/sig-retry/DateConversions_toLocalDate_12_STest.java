package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toLocalDate(Object, Converter)}.
 */
public class DateConversions_toLocalDate_12_STest {

    @Test
    public void testToLocalDate() {
        // ----- 1. Convert a java.util.Date to LocalDate -----
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.MAY, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date javaUtilDate = cal.getTime();

        // Mock a Converter – the conversion of a java.util.Date should not require it,
        // but DateConversions accesses Converter.getOptions().getZoneId(), so we must stub those.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        LocalDate fromDate = DateConversions.toLocalDate(javaUtilDate, mockConverter);
        assertEquals(LocalDate.of(2023, 5, 15), fromDate);

        // ----- 2. Pass a LocalDate directly – should be returned unchanged -----
        LocalDate original = LocalDate.of(2021, 12, 31);
        LocalDate fromLocalDate = DateConversions.toLocalDate(original, mockConverter);
        // The method is expected to return the same instance when the input is already a LocalDate.
        assertSame(original, fromLocalDate);
    }
}

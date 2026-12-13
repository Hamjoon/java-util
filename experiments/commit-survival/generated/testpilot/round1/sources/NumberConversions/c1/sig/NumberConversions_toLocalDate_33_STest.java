package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link NumberConversions#toLocalDate(Object, Converter)}.
 */
public class NumberConversions_toLocalDate_33_STest {

    @Test
    public void testToLocalDate() {
        // Create a mock Converter – the implementation under test does not need any
        // specific behaviour from it for the cases we cover.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Direct LocalDate input should be returned unchanged.
        LocalDate inputLocalDate = LocalDate.of(2021, 12, 31);
        LocalDate resultFromLocalDate = NumberConversions.toLocalDate(inputLocalDate, mockConverter);
        assertEquals("When a LocalDate is supplied it should be returned unchanged", inputLocalDate, resultFromLocalDate);

        // 2️⃣ java.util.Date should be converted to the same calendar date in UTC.
        Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCal.clear(); // reset all fields
        utcCal.set(2020, Calendar.JANUARY, 15, 0, 0, 0);
        utcCal.set(Calendar.MILLISECOND, 0);
        Date utilDate = utcCal.getTime();

        LocalDate expectedFromDate = LocalDate.of(2020, 1, 15);
        LocalDate resultFromDate = NumberConversions.toLocalDate(utilDate, mockConverter);
        assertEquals("java.util.Date should be converted to the correct LocalDate (UTC)", expectedFromDate, resultFromDate);
    }
}

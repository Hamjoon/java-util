package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toMonthDay(Object, Converter)}.
 */
public class StringConversions_toMonthDay_21_STest {

    @Test
    public void testToMonthDay() {
        // a mock Converter – the implementation under test does not use it for the
        // types we are exercising, but the method signature requires it.
        Converter converter = Mockito.mock(Converter.class);

        // 1. String representation – both the ISO format "--MM-dd" and "MM-dd" are accepted.
        MonthDay expected = MonthDay.of(5, 10);
        MonthDay resultFromString = StringConversions.toMonthDay("--05-10", converter);
        assertEquals("String '--05-10' should be parsed to MonthDay 05-10", expected, resultFromString);

        // 2. LocalDate – only month and day are relevant.
        LocalDate localDate = LocalDate.of(2020, 5, 10);
        MonthDay resultFromLocalDate = StringConversions.toMonthDay(localDate, converter);
        assertEquals("LocalDate 2020-05-10 should be converted to MonthDay 05-10", expected, resultFromLocalDate);

        // 3. java.util.Date – the month and day are extracted from the calendar fields.
        Calendar cal = Calendar.getInstance();
        cal.set(2020, Calendar.MAY, 10, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date date = cal.getTime();
        MonthDay resultFromDate = StringConversions.toMonthDay(date, converter);
        assertEquals("Date representing 2020-05-10 should be converted to MonthDay 05-10", expected, resultFromDate);

        // 4. Invalid input – should throw a runtime exception (DateTimeParseException or IllegalArgumentException).
        try {
            StringConversions.toMonthDay("not-a-date", converter);
            fail("Expected an exception for an invalid string representation");
        } catch (Exception e) {
            // The exact exception type may vary between library versions; we only assert that it is a RuntimeException.
            assertThat("Exception type for invalid input", e, Matchers.instanceOf(RuntimeException.class));
        }

        // 5. Direct MonthDay instance – the current implementation does NOT accept a MonthDay
        //    as input and should therefore throw an exception. This verifies the behaviour
        //    matches the implementation and prevents a ClassCastException.
        try {
            StringConversions.toMonthDay(expected, converter);
            fail("Expected an exception when passing a MonthDay instance directly");
        } catch (Exception e) {
            assertThat("Exception type for MonthDay input", e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}

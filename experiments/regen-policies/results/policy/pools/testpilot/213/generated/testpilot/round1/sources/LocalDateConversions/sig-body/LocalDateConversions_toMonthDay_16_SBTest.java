package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.MonthDay;

public class LocalDateConversions_toMonthDay_16_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange – a valid LocalDate
        LocalDate date = LocalDate.of(2023, 5, 15);
        MonthDay expected = MonthDay.of(5, 15);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the LocalDate to MonthDay
        MonthDay result = LocalDateConversions.toMonthDay(date, mockConverter);

        // Assert – the conversion is correct
        assertEquals("MonthDay should match the month and day of the LocalDate", expected, result);

        // ---- Edge cases ----

        // Null input should result in a NullPointerException from MonthDay.from(null)
        try {
            LocalDateConversions.toMonthDay(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException ignored) {
            // Expected path
        }

        // Wrong type input should cause a ClassCastException during the cast to LocalDate
        try {
            LocalDateConversions.toMonthDay("2023-05-15", mockConverter);
            fail("Expected ClassCastException when converting a non‑LocalDate object");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}

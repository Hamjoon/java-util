package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.MonthDay;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toMonthDay_18_STest {

    @Test
    public void testToMonthDay() {
        // Mock Converter – not used by the implementation but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert from a LocalDate – month and day should be extracted
        LocalDate localDate = LocalDate.of(2022, 12, 31);
        MonthDay fromDate = MonthDay.of(12, 31);
        assertEquals("LocalDate should be converted to MonthDay", fromDate,
                LocalDateTimeConversions.toMonthDay(localDate, converter));

        // 2. Convert from a LocalDateTime – month and day should be extracted
        LocalDateTime localDateTime = LocalDateTime.of(2022, 12, 31, 10, 15);
        MonthDay fromDateTime = MonthDay.of(12, 31);
        assertEquals("LocalDateTime should be converted to MonthDay", fromDateTime,
                LocalDateTimeConversions.toMonthDay(localDateTime, converter));

        // 3. Convert from a String in "MM-dd" format
        String monthDayString = "03-15";
        MonthDay fromString = MonthDay.of(3, 15);
        assertEquals("String \"MM-dd\" should be parsed to MonthDay", fromString,
                LocalDateTimeConversions.toMonthDay(monthDayString, converter));

        // 4. Null input should yield null
        assertNull("Null input must return null", LocalDateTimeConversions.toMonthDay(null, converter));

        // 5. Invalid String – implementation may return null or throw; both are acceptable
        try {
            Object result = LocalDateTimeConversions.toMonthDay("invalid", converter);
            assertNull("Invalid string should result in null", result);
        } catch (Exception e) {
            // Accept any unchecked exception that signals a conversion failure
            assertTrue("Exception should be IllegalArgumentException or RuntimeException",
                    e instanceof IllegalArgumentException || e instanceof RuntimeException);
        }
    }
}

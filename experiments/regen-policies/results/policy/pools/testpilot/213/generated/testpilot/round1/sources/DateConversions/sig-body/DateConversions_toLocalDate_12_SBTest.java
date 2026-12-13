package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.*;
import java.util.Date;
import java.util.TimeZone;

public class DateConversions_toLocalDate_12_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange
        // Use a mock Converter – the current implementation of DateConversions does not require it for the
        // types we are testing, but the method signature forces us to supply one.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Test conversion from a LocalDateTime – the date part should be extracted correctly.
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MAY, 17, 15, 30, 45);
        LocalDate expectedFromLdt = LocalDate.of(2023, Month.MAY, 17);
        LocalDate resultFromLdt = DateConversions.toLocalDate(ldt, mockConverter);
        assertEquals("LocalDate should be extracted from LocalDateTime", expectedFromLdt, resultFromLdt);

        // 2) Test conversion from a java.util.Date.
        // Force the JVM default time‑zone to UTC so the result is deterministic regardless of the environment.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
            Instant instant = Instant.parse("2023-05-17T15:30:45Z");
            Date date = Date.from(instant);
            LocalDate expectedFromDate = LocalDate.of(2023, Month.MAY, 17);
            LocalDate resultFromDate = DateConversions.toLocalDate(date, mockConverter);
            assertEquals("LocalDate should be derived from java.util.Date in UTC", expectedFromDate, resultFromDate);
        } finally {
            // Restore original default zone to avoid side effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }
}

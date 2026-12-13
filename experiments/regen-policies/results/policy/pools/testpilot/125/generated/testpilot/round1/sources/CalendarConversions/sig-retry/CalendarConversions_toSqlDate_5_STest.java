package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.sql.Date;
import java.time.LocalDate;
import org.mockito.Mockito;

public class CalendarConversions_toSqlDate_5_STest {

    @Test
    public void testToSqlDate() {
        // Arrange: a known calendar date/time (including time components)
        Calendar calendar = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 45);
        calendar.set(Calendar.MILLISECOND, 123);

        // A mock Converter – CalendarConversions does not use it for Calendar inputs,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to java.sql.Date
        Date sqlDate = CalendarConversions.toSqlDate(calendar, mockConverter);

        // Assert: the result is a java.sql.Date representing the same *date* (time truncated)
        Date expected = Date.valueOf(LocalDate.of(2023, 1, 15));

        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        // Compare only the date part (ignore any time component that might be present)
        assertEquals("Converted java.sql.Date should match the expected date",
                     expected.toLocalDate(),
                     sqlDate.toLocalDate());
        assertTrue("Result should be an instance of java.sql.Date", sqlDate instanceof Date);
    }
}

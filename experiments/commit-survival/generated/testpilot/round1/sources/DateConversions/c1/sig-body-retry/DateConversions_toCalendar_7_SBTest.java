package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Calendar;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a Date instance representing a known epoch millisecond value
        long expectedMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date date = new Date(expectedMillis);

        // The converter is not used when the input is already a Date,
        // but we provide a mock to satisfy the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Calendar result = DateConversions.toCalendar(date, converter);

        // Assert: the Calendar is created and contains the expected time
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar should contain the expected epoch milliseconds",
                     expectedMillis, result.getTimeInMillis());
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class CalendarConversions_toBigDecimal_12_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a Calendar with a known millisecond value
        Calendar calendar = new GregorianCalendar();
        calendar.setTimeInMillis(123_456_789L);
        BigDecimal expected = new BigDecimal(123_456_789L);

        // A mock Converter – it should never be invoked for a Calendar input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the Calendar to BigDecimal
        BigDecimal actual = CalendarConversions.toBigDecimal(calendar, mockConverter);

        // Assert: the conversion yields the expected BigDecimal
        assertEquals(expected, actual);

        // Verify that the mock Converter was not used
        Mockito.verifyZeroInteractions(mockConverter);

        // Additional check: a null source should return null (still without using the converter)
        assertNull(CalendarConversions.toBigDecimal(null, mockConverter));
    }
}

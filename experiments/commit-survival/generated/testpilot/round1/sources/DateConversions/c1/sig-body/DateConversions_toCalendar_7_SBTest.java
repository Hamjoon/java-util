package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.Calendar;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: mock a Converter that always returns a known epoch millisecond value
        Converter converter = Mockito.mock(Converter.class);
        long expectedMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        // Act: invoke the method under test
        Calendar result = DateConversions.toCalendar("anyInput", converter);

        // Assert: the Calendar is created and contains the expected time
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar should contain the mocked epoch milliseconds",
                     expectedMillis, result.getTimeInMillis());
    }
}

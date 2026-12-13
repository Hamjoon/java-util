package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#create(long, Converter)}.
 */
public class CalendarConversions_create_15_STest {

    @Test
    public void testCreate() {
        // Arrange: a known epoch‑millisecond value and a mock Converter (no behaviour required)
        long epochMilli = 1_642_548_800_000L; // 2022‑01‑01T00:00:00Z
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static factory method
        Calendar calendar = CalendarConversions.create(epochMilli, mockConverter);

        // Assert: the returned Calendar is not null and holds the exact epoch milliseconds supplied
        assertNotNull("Calendar should not be null", calendar);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                     epochMilli, calendar.getTimeInMillis());

        // The method is expected to ignore the Converter for this overload,
        // therefore no interactions should have occurred.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

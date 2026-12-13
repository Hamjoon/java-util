package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CalendarConversions#create(long, Converter)}.
 */
public class CalendarConversions_create_15_STest {

    @Test
    public void testCreate() {
        // Arrange: a known epoch‑millisecond value
        long epochMilli = 1_620_548_800_000L; // 2021‑06‑01T00:00:00Z

        // A mock Converter – the method under test should not depend on it for the basic conversion
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: create a Calendar using the static method
        java.util.Calendar calendar = CalendarConversions.create(epochMilli, mockConverter);

        // Assert: the Calendar reflects the supplied epoch milliseconds
        assertNotNull("Calendar should not be null", calendar);
        assertEquals("Calendar time should match the supplied epoch milliseconds",
                     epochMilli, calendar.getTimeInMillis());

        // Verify that the mock Converter was not used (the implementation does not call it)
        // In newer Mockito versions, verifyZeroInteractions is replaced by verifyNoInteractions
        Mockito.verifyNoInteractions(mockConverter);
    }
}

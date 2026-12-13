package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.Date;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link DateConversions#toCalendar(Object, Converter)}.
 */
public class DateConversions_toCalendar_7_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a mock Converter that returns a known Date when asked to convert to Date
        Converter mockConverter = Mockito.mock(Converter.class);
        final long expectedMillis = 1_617_123_456_789L; // arbitrary epoch millis
        Date expectedDate = new Date(expectedMillis);
        Mockito.when(mockConverter.convert(any(), eq(Date.class))).thenReturn(expectedDate);

        // Act: invoke the method under test with a dummy input that forces the conversion path
        Object dummyInput = new Object(); // the actual value is irrelevant because the mock ignores it
        Calendar result = DateConversions.toCalendar(dummyInput, mockConverter);

        // Assert: the returned Calendar should contain the expected time in milliseconds
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should contain the millis returned by the mock Converter",
                     expectedMillis, result.getTimeInMillis());

        // Verify: the mock Converter's convert method was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(dummyInput), eq(Date.class));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Calendar;

import static org.mockito.Mockito.*;

public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: create a mock Converter that pretends to convert any input to a known long value
        Converter mockConverter = mock(Converter.class);
        final long expectedMillis = 1_617_123_456_789L; // an arbitrary epoch‑millis value
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(expectedMillis);

        // Act: invoke the method under test
        Object dummyInput = "does-not-matter";
        Calendar result = NumberConversions.toCalendar(dummyInput, mockConverter);

        // Assert: the result is a Calendar with the expected time in millis
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar time should match the converted long value",
                     expectedMillis, result.getTimeInMillis());

        // Verify that the converter was asked to convert the original object to Long
        verify(mockConverter, times(1)).convert(eq(dummyInput), eq(Long.class));
    }
}

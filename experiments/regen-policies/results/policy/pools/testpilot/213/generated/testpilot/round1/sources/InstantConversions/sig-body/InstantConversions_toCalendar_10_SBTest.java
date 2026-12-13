package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import org.mockito.Mockito;

/**
 * Tests for {@link InstantConversions#toCalendar(Object, Converter)}.
 */
public class InstantConversions_toCalendar_10_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: an Instant representing a known epoch‑millisecond value
        Instant instant = Instant.ofEpochMilli(123_456_789L);

        // Mock a Converter that will be used by InstantConversions.toLong(...)
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's Converter is expected to have a method:
        //   <T> T convert(Object from, Class<T> to);
        // Stub it to return the epoch‑millis when asked for a Long.
        Mockito.when(mockConverter.convert(Mockito.eq(instant), Mockito.eq(Long.class)))
               .thenReturn(123_456_789L);

        // Act: invoke the method under test
        Calendar result = InstantConversions.toCalendar(instant, mockConverter);

        // Assert: the Calendar is not null and contains the expected time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time should match the mocked epoch millis",
                     123_456_789L, result.getTimeInMillis());

        // Verify that the converter was actually used
        Mockito.verify(mockConverter).convert(instant, Long.class);
    }
}

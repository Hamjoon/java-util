package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.util.Calendar;
import java.util.TimeZone;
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
        // Stub conversion to Long
        Mockito.when(mockConverter.convert(Mockito.eq(instant), Mockito.eq(Long.class)))
               .thenReturn(123_456_789L);

        // Mock ConverterOptions to avoid NPE when InstantConversions accesses getOptions().getTimeZone()
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act: invoke the method under test
        Calendar result = InstantConversions.toCalendar(instant, mockConverter);

        // Assert: the Calendar is not null and contains the expected time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar time should match the mocked epoch millis",
                     123_456_789L, result.getTimeInMillis());

        // Verify that the converter was actually used for the Long conversion
        Mockito.verify(mockConverter).convert(instant, Long.class);
        // Verify that the options were queried for the time zone
        Mockito.verify(mockConverter).getOptions();
        Mockito.verify(mockOptions).getTimeZone();
    }
}

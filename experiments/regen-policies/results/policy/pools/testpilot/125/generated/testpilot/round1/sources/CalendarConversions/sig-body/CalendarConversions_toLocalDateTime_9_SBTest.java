package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link CalendarConversions#toLocalDateTime(Object, Converter)}.
 */
public class CalendarConversions_toLocalDateTime_9_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter that will be asked to convert the source object
        // to a ZonedDateTime. We return a known ZonedDateTime so we can verify the
        // resulting LocalDateTime.
        Converter mockConverter = mock(Converter.class);
        Object source = new Object(); // the actual value is irrelevant – the mock decides the result

        ZonedDateTime expectedZoned = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                15, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("UTC")  // zone
        );

        // Stub the converter: when asked to convert the source to ZonedDateTime, return the above.
        when(mockConverter.convert(source, ZonedDateTime.class)).thenReturn(expectedZoned);

        // Act – invoke the method under test.
        LocalDateTime result = CalendarConversions.toLocalDateTime(source, mockConverter);

        // Assert – the result should be the LocalDateTime part of the ZonedDateTime we supplied.
        LocalDateTime expectedLocal = expectedZoned.toLocalDateTime();
        assertEquals("The LocalDateTime returned by toLocalDateTime should match the ZonedDateTime's local part",
                expectedLocal, result);

        // Verify that the converter was called exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(source, ZonedDateTime.class);
        verifyNoMoreInteractions(mockConverter);
    }
}

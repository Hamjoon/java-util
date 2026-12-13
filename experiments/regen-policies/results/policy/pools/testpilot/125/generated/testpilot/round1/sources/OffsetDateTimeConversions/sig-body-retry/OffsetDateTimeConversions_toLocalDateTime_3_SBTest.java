package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test – supplies a non‑null {@link Converter} instance (a Mockito mock) to avoid the
 * NullPointerException that occurs when {@code null} is passed as the second argument.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // ----- Test conversion from an OffsetDateTime instance -----
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHours(-5));   // offset -05:00

        LocalDateTime expected = offsetDateTime.toLocalDateTime();

        // Create a mock Converter – the conversion logic does not depend on the options,
        // it only needs a non‑null instance.
        Converter mockConverter = mock(Converter.class);
        // If the implementation ever calls getOptions(), return null (the default behaviour).
        when(mockConverter.getOptions()).thenReturn(null);

        // The method under test should return the same LocalDateTime
        LocalDateTime actualFromOffset = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, mockConverter);
        assertEquals("Conversion from OffsetDateTime failed", expected, actualFromOffset);

        // ----- Test conversion from an ISO‑8601 string representation -----
        String isoString = "2023-05-10T15:30:45-05:00";

        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("Conversion from ISO‑8601 string failed", expected, actualFromString);
    }
}

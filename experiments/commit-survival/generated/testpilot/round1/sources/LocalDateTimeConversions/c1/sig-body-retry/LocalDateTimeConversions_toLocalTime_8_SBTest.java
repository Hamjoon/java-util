package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code LocalDateTimeConversions.toLocalTime(Object, Converter)} method.
 * The test verifies that a {@link LocalDateTime} is correctly converted to its
 * {@link java.time.LocalTime} component without the need for the {@code Converter}
 * to intervene.
 */
public class LocalDateTimeConversions_toLocalTime_8_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known LocalDateTime and a mock Converter (not used for this path)
        LocalDateTime localDateTime = LocalDateTime.of(
                2023, 5, 10,               // year, month, day
                14, 30, 45, 123_456_789    // hour, minute, second, nano
        );
        LocalTime expected = localDateTime.toLocalTime();

        // The Converter is required by the method signature but will not be called
        // because the implementation short‑circuits when the input is already a LocalDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        LocalTime actual = LocalDateTimeConversions.toLocalTime(localDateTime, mockConverter);

        // Assert – the returned LocalTime must match the expected value
        assertEquals("The LocalTime extracted from the LocalDateTime is incorrect.", expected, actual);

        // Verify that the mock Converter was never used (optional safety check)
        Mockito.verifyNoInteractions(mockConverter);
    }
}

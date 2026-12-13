package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code LocalDateTimeConversions.toLocalTime(Object, Converter)} method.
 * The test verifies that a {@link ZonedDateTime} is correctly converted to its
 * {@link java.time.LocalTime} component without the need for the {@code Converter}
 * to intervene.
 */
public class LocalDateTimeConversions_toLocalTime_8_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a known ZonedDateTime and a mock Converter (not used for this path)
        ZonedDateTime zonedDateTime = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                14, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneId.of("UTC")           // zone
        );
        LocalTime expected = zonedDateTime.toLocalTime();

        // The Converter is required by the method signature but will not be called
        // because the implementation short‑circuits when the input is already a ZonedDateTime.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        LocalTime actual = LocalDateTimeConversions.toLocalTime(zonedDateTime, mockConverter);

        // Assert – the returned LocalTime must match the expected value
        assertEquals("The LocalTime extracted from the ZonedDateTime is incorrect.", expected, actual);

        // Verify that the mock Converter was never used (optional safety check)
        Mockito.verifyNoInteractions(mockConverter);
    }
}

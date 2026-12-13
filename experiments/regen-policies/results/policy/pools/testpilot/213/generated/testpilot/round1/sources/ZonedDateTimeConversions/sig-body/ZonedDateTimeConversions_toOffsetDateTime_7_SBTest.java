package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toOffsetDateTime_7_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a known ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0,
                ZoneId.of("Europe/Paris")); // DST offset +02:00 at this date

        // Act – convert using the method under test
        OffsetDateTime result = ZonedDateTimeConversions.toOffsetDateTime(
                zdt,
                Mockito.mock(Converter.class));

        // Assert – the result must equal the standard conversion
        OffsetDateTime expected = zdt.toOffsetDateTime();
        assertEquals("Converted OffsetDateTime does not match expected value", expected, result);

        // Additional check – passing an incompatible type should throw ClassCastException
        try {
            ZonedDateTimeConversions.toOffsetDateTime(
                    "not a ZonedDateTime",
                    Mockito.mock(Converter.class));
            fail("Expected ClassCastException when input is not a ZonedDateTime");
        } catch (ClassCastException ignored) {
            // Expected path
        }
    }
}

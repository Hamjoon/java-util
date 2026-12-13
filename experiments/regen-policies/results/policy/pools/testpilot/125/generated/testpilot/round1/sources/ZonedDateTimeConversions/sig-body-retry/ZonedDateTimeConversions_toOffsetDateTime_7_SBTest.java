package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toOffsetDateTime_7_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known ZonedDateTime (UTC+2) and a mock Converter (unused)
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 45, 123_456_789,
                                            ZoneId.of("Europe/Paris"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert to OffsetDateTime
        OffsetDateTime odt = ZonedDateTimeConversions.toOffsetDateTime(zdt, mockConverter);

        // Assert: the OffsetDateTime has the same instant and the correct offset
        assertNotNull("Resulting OffsetDateTime should not be null", odt);
        assertEquals("Instant should be preserved", zdt.toInstant(), odt.toInstant());
        assertEquals("Offset should match the zone offset at that instant", zdt.getOffset(), odt.getOffset());

        // Additional scenario: passing a non‑ZonedDateTime should throw ClassCastException
        Object notZdt = "I am not a ZonedDateTime";
        try {
            ZonedDateTimeConversions.toOffsetDateTime(notZdt, mockConverter);
            fail("Expected ClassCastException when input is not a ZonedDateTime");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Additional scenario: null input should throw NullPointerException (as per current implementation)
        try {
            ZonedDateTimeConversions.toOffsetDateTime(null, mockConverter);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

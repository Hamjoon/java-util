package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toTimestamp(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toTimestamp_9_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_000_000,   // hour, minute, second, nanosecond
                ZoneId.of("UTC")
        );

        // Act: convert using the static method (converter is not used, so we can mock it)
        Converter mockConverter = Mockito.mock(Converter.class);
        Timestamp result = ZonedDateTimeConversions.toTimestamp(zdt, mockConverter);

        // Assert: the Timestamp should represent the same instant as the ZonedDateTime
        Timestamp expected = Timestamp.from(zdt.toInstant());
        assertEquals("Timestamp value should match the ZonedDateTime instant", expected, result);
        assertEquals("Nanosecond part should be preserved", expected.getNanos(), result.getNanos());

        // Additional check: passing a non‑ZonedDateTime should result in a ClassCastException
        try {
            ZonedDateTimeConversions.toTimestamp("not a ZonedDateTime", mockConverter);
            fail("Expected ClassCastException when passing an incompatible type");
        } catch (ClassCastException e) {
            // Expected path – test passes
        }

        // Additional check: passing null should result in a NullPointerException
        try {
            ZonedDateTimeConversions.toTimestamp(null, mockConverter);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException e) {
            // Expected path – test passes
        }
    }
}

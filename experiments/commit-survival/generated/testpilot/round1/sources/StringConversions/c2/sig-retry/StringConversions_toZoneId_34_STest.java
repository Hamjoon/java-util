package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toZoneId(Object, Converter)}.
 *
 * The original test attempted to pass a {@link ZoneId} directly to {@code toZoneId},
 * which caused a {@code ClassCastException} because the implementation expects a
 * {@code String}, {@code TimeZone} or {@code null}.  The test has been adjusted to
 * only use supported input types.
 */
public class StringConversions_toZoneId_34_STest {

    @Test
    public void testToZoneId() {
        // Create a mock Converter – it should never be invoked for the cases we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a simple String representing a ZoneId.
        String zoneString = "UTC";
        ZoneId resultFromString = StringConversions.toZoneId(zoneString, mockConverter);
        assertEquals(ZoneId.of("UTC"), resultFromString);

        // 2. Convert a java.util.TimeZone instance.
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        ZoneId resultFromTimeZone = StringConversions.toZoneId(tz, mockConverter);
        // TimeZone#getID returns "GMT+02:00", which is a valid ZoneId string.
        assertEquals(ZoneId.of("GMT+02:00"), resultFromTimeZone);

        // 3. Convert a null value – should return null.
        ZoneId resultFromNull = StringConversions.toZoneId(null, mockConverter);
        assertNull(resultFromNull);

        // Verify that the mock Converter was never used.
        Mockito.verifyNoInteractions(mockConverter);
    }
}

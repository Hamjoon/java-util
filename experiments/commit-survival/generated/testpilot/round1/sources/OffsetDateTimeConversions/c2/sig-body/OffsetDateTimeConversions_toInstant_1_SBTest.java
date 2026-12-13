package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class OffsetDateTimeConversions_toInstant_1_SBTest {

    @Test
    public void testToInstant() {
        // ----- Normal conversion with UTC offset -----
        OffsetDateTime utc = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneOffset.UTC);
        Instant expectedUtc = utc.toInstant();
        Instant actualUtc = OffsetDateTimeConversions.toInstant(utc, null);
        assertEquals("Instant conversion for UTC OffsetDateTime failed", expectedUtc, actualUtc);

        // ----- Normal conversion with a non‑UTC offset -----
        ZoneOffset offset = ZoneOffset.ofHoursMinutes(2, 30); // +02:30
        OffsetDateTime withOffset = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 0, offset);
        Instant expectedOffset = withOffset.toInstant();
        Converter mockConverter = Mockito.mock(Converter.class); // converter is ignored by the method
        Instant actualOffset = OffsetDateTimeConversions.toInstant(withOffset, mockConverter);
        assertEquals("Instant conversion for non‑UTC OffsetDateTime failed", expectedOffset, actualOffset);

        // ----- Null input should throw NullPointerException -----
        try {
            OffsetDateTimeConversions.toInstant(null, null);
            fail("Expected NullPointerException when 'from' argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        // ----- Wrong type should throw ClassCastException -----
        try {
            OffsetDateTimeConversions.toInstant("not an OffsetDateTime", null);
            fail("Expected ClassCastException when 'from' argument is not an OffsetDateTime");
        } catch (ClassCastException ignored) {
            // expected
        }
    }
}

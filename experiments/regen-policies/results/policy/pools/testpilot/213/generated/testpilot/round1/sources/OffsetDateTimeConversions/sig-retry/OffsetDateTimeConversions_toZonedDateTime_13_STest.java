package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Map;

/**
 * Fixed test for {@link OffsetDateTimeConversions#toZonedDateTime(OffsetDateTime, Converter)}.
 * <p>
 * The original test passed {@code null} as the {@code Converter} argument, which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}.
 * This version supplies a minimal stub {@code Converter} implementation that returns an empty
 * options map. The stub is sufficient for the conversion logic exercised by the test.
 * </p>
 */
public class OffsetDateTimeConversions_toZonedDateTime_13_STest {

    /** Minimal stub implementation of the {@link Converter} interface required for the test. */
    private static final Converter DUMMY_CONVERTER = new Converter() {
        @Override
        public Map<String, Object> getOptions() {
            // The conversion code only needs a non‑null map; an empty map is fine.
            return Collections.emptyMap();
        }

        // All other methods of the Converter interface have default implementations
        // (or are not used by the method under test). If the interface adds new abstract
        // methods in the future, they can be added here with simple stub behaviour.
    };

    @Test
    public void testToZonedDateTime() {
        // Create an OffsetDateTime with a non‑UTC offset and a specific instant
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 30)); // +02:30 offset

        // Convert using the method under test, supplying the dummy converter
        ZonedDateTime zonedDateTime = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, DUMMY_CONVERTER);

        // Verify the conversion preserved the instant and the offset as the zone
        assertNotNull("Resulting ZonedDateTime should not be null", zonedDateTime);
        assertEquals("Instant should be preserved",
                offsetDateTime.toInstant(),
                zonedDateTime.toInstant());
        assertEquals("Zone offset should be preserved as the zone",
                offsetDateTime.getOffset(),
                zonedDateTime.getOffset());

        // Verify that a null source returns null (graceful handling)
        assertNull("Null input should yield null output",
                OffsetDateTimeConversions.toZonedDateTime(null, DUMMY_CONVERTER));
    }
}

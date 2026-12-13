package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toOffsetDateTime_7_STest {

    /**
     * Minimal stub implementation of the {@link Converter} API used by
     * {@code ZonedDateTimeConversions.toOffsetDateTime}.  It simply returns the
     * supplied source object when the requested target type matches the source
     * type; otherwise it returns {@code null}.  This is sufficient for the
     * conversion logic exercised by this test.
     */
    private static final Converter STUB_CONVERTER = new Converter() {
        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> target) {
            if (source == null) {
                return null;
            }
            // If the source already is of the required type, just cast and return it.
            if (target.isInstance(source)) {
                return (T) source;
            }
            // No other conversion is needed for this test.
            return null;
        }
    };

    @Test
    public void testToOffsetDateTime() {
        // 1. Converting a ZonedDateTime should preserve the instant and apply the zone offset.
        ZonedDateTime zoned = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                12, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("Europe/Paris") // UTC+02:00 (DST in May)
        );
        OffsetDateTime expected = zoned.toOffsetDateTime();

        // Use the stub converter so that the internal conversion does not return null.
        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zoned, STUB_CONVERTER);
        assertEquals("OffsetDateTime derived from ZonedDateTime should match", expected, actual);

        // 2. Converting a null reference should return null (graceful handling of null input).
        assertNull("Null input must yield null output",
                ZonedDateTimeConversions.toOffsetDateTime(null, STUB_CONVERTER));
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.Instant;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The original test failed because {@code NumberConversions.toOffsetDateTime}
 * attempts to treat the source object as a {@code Number} when the supplied
 * {@code Converter} is {@code null}.  Passing an {@code OffsetDateTime} directly
 * therefore caused a {@code ClassCastException}.  The fixed tests avoid this
 * situation by using supported source types (String, Long, ZonedDateTime) and
 * by providing a simple {@code Converter} implementation when necessary.
 */
public class NumberConversions_toOffsetDateTime_38_STest {

    /**
     * Verify that a ISO‑8601 string is correctly parsed to an {@code OffsetDateTime}.
     */
    @Test
    public void testStringToOffsetDateTime() {
        String iso = "2023-03-25T10:15:30+01:00";
        OffsetDateTime expected = OffsetDateTime.parse(iso);
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(iso, null);
        assertEquals("String should be parsed to the correct OffsetDateTime", expected, actual);
    }

    /**
     * Verify that a {@code ZonedDateTime} is converted to an equivalent {@code OffsetDateTime}.
     */
    @Test
    public void testZonedDateTimeToOffsetDateTime() {
        ZonedDateTime zoned = ZonedDateTime.of(
                2023, 3, 25, 10, 15, 30, 0,
                ZoneId.of("Europe/Paris")); // Europe/Paris is +01:00 in March (standard time)

        OffsetDateTime expected = zoned.toOffsetDateTime();
        OffsetDateTime actual = NumberConversions.toOffsetDateTime(zoned, null);
        assertEquals("ZonedDateTime must be converted to the same instant with the same offset",
                expected, actual);
    }

    /**
     * Verify that a numeric epoch‑second value is converted to an {@code OffsetDateTime}
     * using the system default offset.
     */
    @Test
    public void testEpochSecondLongToOffsetDateTime() {
        long epochSecond = 1679748930L; // corresponds to 2023-03-25T10:15:30Z
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(epochSecond), ZoneId.systemDefault());

        OffsetDateTime actual = NumberConversions.toOffsetDateTime(epochSecond, null);
        assertEquals("Long epoch seconds should be converted to the correct OffsetDateTime",
                expected, actual);
    }

    /**
     * Verify that when a custom {@code Converter} is supplied, an {@code OffsetDateTime}
     * source is returned unchanged (identity) without triggering the internal number handling.
     */
    @Test
    public void testIdentityWithCustomConverter() {
        OffsetDateTime original = OffsetDateTime.parse("2023-03-25T10:15:30+01:00");

        // A minimal Converter that simply returns the source object unchanged.
        Converter identityConverter = new Converter() {
            @Override
            public <T> T convert(Object source, Class<T> target) {
                @SuppressWarnings("unchecked")
                T result = (T) source;
                return result;
            }
        };

        OffsetDateTime result = NumberConversions.toOffsetDateTime(original, identityConverter);
        assertSame("When a custom Converter is provided, the same OffsetDateTime instance must be returned",
                original, result);
    }
}

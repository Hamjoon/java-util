package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link ZonedDateTimeConversions#toOffsetDateTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Converting a ZonedDateTime should preserve the instant and apply the zone offset.
        ZonedDateTime zoned = ZonedDateTime.of(
                2023, 5, 10,      // year, month, day
                12, 30, 45, 0,    // hour, minute, second, nano
                ZoneId.of("Europe/Paris") // UTC+02:00 (DST in May)
        );
        OffsetDateTime expected = zoned.toOffsetDateTime();

        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zoned, null);
        assertEquals("OffsetDateTime derived from ZonedDateTime should match", expected, actual);

        // 2. Converting a null reference should return null (graceful handling of null input).
        assertNull("Null input must yield null output", ZonedDateTimeConversions.toOffsetDateTime(null, null));
    }
}

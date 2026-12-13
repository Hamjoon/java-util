package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_38_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Direct OffsetDateTime instance should be returned unchanged (identity)
        OffsetDateTime original = OffsetDateTime.parse("2023-03-25T10:15:30+01:00");
        OffsetDateTime result = NumberConversions.toOffsetDateTime(original, null);
        assertSame("When the source is already an OffsetDateTime the same instance must be returned",
                original, result);

        // 2. ZonedDateTime should be converted to an equivalent OffsetDateTime
        ZonedDateTime zoned = ZonedDateTime.of(2023, 3, 25, 10, 15, 30, 0,
                ZoneId.of("Europe/Paris")); // Europe/Paris is +01:00 in March (standard time)
        OffsetDateTime expectedFromZoned = zoned.toOffsetDateTime();
        OffsetDateTime fromZoned = NumberConversions.toOffsetDateTime(zoned, null);
        assertEquals("ZonedDateTime must be converted to the same instant with the same offset",
                expectedFromZoned, fromZoned);
    }
}

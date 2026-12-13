package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Calendar;

/**
 * Fixed test for {@link OffsetDateTimeConversions#toCalendar(OffsetDateTime, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}.
 * This version supplies a real {@link Converter} instance, allowing the conversion to succeed.
 */
public class OffsetDateTimeConversions_toCalendar_8_STest {

    @Test
    public void testToCalendar() {
        // Create a known OffsetDateTime instance with a non‑UTC offset
        OffsetDateTime odt = OffsetDateTime.of(
                2021,               // year
                5,                  // month
                15,                 // day
                10,                 // hour
                30,                 // minute
                45,                 // second
                123_000_000,        // nanosecond (123 ms)
                ZoneOffset.ofHours(-5) // offset -05:00
        );

        // Provide a real Converter instance (no special options needed for this test)
        Converter converter = new Converter();

        // Convert using the static method under test
        Calendar cal = OffsetDateTimeConversions.toCalendar(odt, converter);

        // Verify the conversion result
        assertNotNull("Calendar should not be null", cal);
        assertEquals("Epoch milliseconds must match",
                odt.toInstant().toEpochMilli(),
                cal.getTimeInMillis());

        // Calendar stores the zone offset in the ZONE_OFFSET field (DST_OFFSET is 0 for fixed offsets)
        int expectedOffsetMs = odt.getOffset().getTotalSeconds() * 1000;
        assertEquals("Calendar zone offset must reflect the OffsetDateTime offset",
                expectedOffsetMs,
                cal.get(Calendar.ZONE_OFFSET));
    }
}

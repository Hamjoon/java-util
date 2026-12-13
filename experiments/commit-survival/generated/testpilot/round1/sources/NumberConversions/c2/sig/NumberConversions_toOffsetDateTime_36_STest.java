package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Convert an ISO‑8601 string that already contains an offset.
        String isoString = "2021-12-31T23:59:59+00:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = NumberConversions.toOffsetDateTime(isoString, null);
        assertEquals("String ISO conversion failed", expectedFromString, actualFromString);

        // 2. Convert a LocalDateTime – the method should treat it as a date‑time at UTC.
        LocalDateTime ldt = LocalDateTime.of(2022, 5, 15, 10, 30, 45);
        OffsetDateTime expectedFromLDT = ldt.atOffset(ZoneOffset.UTC);
        OffsetDateTime actualFromLDT = NumberConversions.toOffsetDateTime(ldt, null);
        assertEquals("LocalDateTime conversion (UTC) failed", expectedFromLDT, actualFromLDT);

        // 3. Pass an existing OffsetDateTime – the same instance (or an equal one) should be returned.
        OffsetDateTime original = OffsetDateTime.of(2023, 3, 10, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        OffsetDateTime fromOffset = NumberConversions.toOffsetDateTime(original, null);
        assertEquals("OffsetDateTime should be returned unchanged", original, fromOffset);

        // 4. Convert a java.util.Date – it should be interpreted as an instant at UTC.
        Date date = new Date(1_640_995_200_000L); // 2022-01-01T00:00:00Z
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
        OffsetDateTime actualFromDate = NumberConversions.toOffsetDateTime(date, null);
        assertEquals("Date conversion to OffsetDateTime failed", expectedFromDate, actualFromDate);
    }
}

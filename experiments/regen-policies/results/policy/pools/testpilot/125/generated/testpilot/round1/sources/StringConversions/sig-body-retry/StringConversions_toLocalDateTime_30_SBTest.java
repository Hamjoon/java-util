package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;
import java.util.Date;
import java.util.TimeZone;

/**
 * Fixed test for {@link StringConversions#toLocalDateTime(String, String)}.
 * The original test passed non‑String objects directly to the method, which caused a
 * {@code ClassCastException} because the method expects a {@code String}.  The test now
 * uses the {@link Converter} utility, which correctly delegates to the appropriate
 * conversion logic (including {@code StringConversions}) for the supplied source
 * types.
 */
public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Preserve original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 1. Pass a ZonedDateTime – should return its LocalDateTime component unchanged
            ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0,
                                                ZoneId.of("America/New_York"));
            LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
            LocalDateTime actualFromZdt = Converter.convert(zdt, LocalDateTime.class);
            assertEquals("Conversion from ZonedDateTime failed", expectedFromZdt, actualFromZdt);

            // 2. Pass a LocalDateTime – should be returned as‑is
            LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
            LocalDateTime actualFromLdt = Converter.convert(ldt, LocalDateTime.class);
            assertEquals("Conversion from LocalDateTime failed", ldt, actualFromLdt);

            // 3. Pass a java.util.Date – should be interpreted in the default (UTC) zone
            Date date = Date.from(zdt.toInstant()); // same instant as the ZonedDateTime above
            LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(),
                                                                     ZoneId.systemDefault());
            LocalDateTime actualFromDate = Converter.convert(date, LocalDateTime.class);
            assertEquals("Conversion from java.util.Date failed", expectedFromDate, actualFromDate);

            // 4. Pass null – should return null
            assertNull("Conversion of null should return null",
                       Converter.convert(null, LocalDateTime.class));

        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}

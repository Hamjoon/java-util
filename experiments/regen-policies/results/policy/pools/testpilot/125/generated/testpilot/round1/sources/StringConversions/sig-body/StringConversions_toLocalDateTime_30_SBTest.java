package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;
import java.util.TimeZone;

public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Preserve original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        try {
            // 1. Pass a ZonedDateTime – should return its LocalDateTime component unchanged
            ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("America/New_York"));
            LocalDateTime expectedFromZdt = zdt.toLocalDateTime();
            LocalDateTime actualFromZdt = StringConversions.toLocalDateTime(zdt, null);
            assertEquals("Conversion from ZonedDateTime failed", expectedFromZdt, actualFromZdt);

            // 2. Pass a LocalDateTime – should be returned as‑is
            LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
            LocalDateTime actualFromLdt = StringConversions.toLocalDateTime(ldt, null);
            assertEquals("Conversion from LocalDateTime failed", ldt, actualFromLdt);

            // 3. Pass a java.util.Date – should be interpreted in the default (UTC) zone
            Date date = Date.from(zdt.toInstant()); // same instant as the ZonedDateTime above
            LocalDateTime expectedFromDate = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
            LocalDateTime actualFromDate = StringConversions.toLocalDateTime(date, null);
            assertEquals("Conversion from java.util.Date failed", expectedFromDate, actualFromDate);

            // 4. Pass null – should return null
            assertNull("Conversion of null should return null", StringConversions.toLocalDateTime(null, null));

        } finally {
            // Restore original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}

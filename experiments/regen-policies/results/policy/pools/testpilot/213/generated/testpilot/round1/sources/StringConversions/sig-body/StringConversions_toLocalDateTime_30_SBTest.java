package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.TimeZone;

/**
 * Tests for {@link StringConversions#toLocalDateTime(Object, Converter)}.
 */
public class StringConversions_toLocalDateTime_30_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Ensure the JVM default zone is UTC so that Date → ZonedDateTime conversion is deterministic.
        TimeZone originalZone = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // 1) Direct ZonedDateTime input – should return its LocalDateTime part unchanged.
            ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
            LocalDateTime expectedLdt = zdt.toLocalDateTime();
            LocalDateTime actualLdt = StringConversions.toLocalDateTime(zdt, (Converter) null);
            assertEquals("LocalDateTime derived from ZonedDateTime should match", expectedLdt, actualLdt);

            // 2) java.util.Date input – should be interpreted as an instant in the default zone (UTC here)
            //    and then converted to a LocalDateTime.
            Date date = Date.from(zdt.toInstant());
            LocalDateTime ldtFromDate = StringConversions.toLocalDateTime(date, (Converter) null);
            assertEquals("LocalDateTime derived from Date should match ZonedDateTime's LocalDateTime",
                         expectedLdt, ldtFromDate);

            // 3) Null input – should return null rather than throwing.
            assertNull("Null input must yield null result",
                       StringConversions.toLocalDateTime(null, (Converter) null));
        } finally {
            // Restore original default time zone to avoid side‑effects on other tests.
            TimeZone.setDefault(originalZone);
        }
    }
}

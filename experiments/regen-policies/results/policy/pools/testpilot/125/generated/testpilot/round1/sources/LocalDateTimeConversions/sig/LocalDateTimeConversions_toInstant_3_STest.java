package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.sql.Timestamp;

public class LocalDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // 1. Direct Instant should be returned unchanged
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");
        assertEquals("Instant input should be returned unchanged",
                instant, LocalDateTimeConversions.toInstant(instant, null));

        // 2. java.util.Date should be converted to the same Instant
        Date date = Date.from(instant);
        assertEquals("Date should be converted to the same Instant",
                instant, LocalDateTimeConversions.toInstant(date, null));

        // 3. java.sql.Timestamp should be converted to the same Instant
        Timestamp timestamp = Timestamp.from(instant);
        assertEquals("Timestamp should be converted to the same Instant",
                instant, LocalDateTimeConversions.toInstant(timestamp, null));

        // 4. LocalDateTime should be converted using the system default zone
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        Instant expectedFromLdt = ldt.atZone(ZoneId.systemDefault()).toInstant();
        assertEquals("LocalDateTime should be converted using system default zone",
                expectedFromLdt, LocalDateTimeConversions.toInstant(ldt, null));
    }
}

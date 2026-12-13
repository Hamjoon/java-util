package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.LocalDateTime;
import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // ----- Test conversion from an OffsetDateTime instance -----
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHours(-5));   // offset -05:00

        LocalDateTime expected = offsetDateTime.toLocalDateTime();

        // The method under test should return the same LocalDateTime
        LocalDateTime actualFromOffset = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, null);
        assertEquals("Conversion from OffsetDateTime failed", expected, actualFromOffset);

        // ----- Test conversion from an ISO‑8601 string representation -----
        String isoString = "2023-05-10T15:30:45-05:00";

        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(isoString, null);
        assertEquals("Conversion from ISO‑8601 string failed", expected, actualFromString);
    }
}

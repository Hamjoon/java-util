package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Tests for {@link NumberConversions#toLocalDateTime(Object, Converter)}.
 */
public class NumberConversions_toLocalDateTime_34_STest {

    @Test
    public void testToLocalDateTime() {
        // ----- Test conversion from java.sql.Timestamp (as epoch milliseconds) -----
        LocalDateTime expectedFromTimestamp = LocalDateTime.of(2023, 5, 10, 12, 34, 56);
        Timestamp timestamp = Timestamp.valueOf(expectedFromTimestamp);

        // NumberConversions expects a Number (epoch millis) for Timestamp conversion,
        // so we pass the millisecond value explicitly.
        LocalDateTime actualFromTimestamp = NumberConversions.toLocalDateTime(timestamp.getTime(), null);
        assertEquals("Timestamp should be converted to the same LocalDateTime",
                     expectedFromTimestamp, actualFromTimestamp);

        // ----- Test conversion from ISO‑8601 String -----
        String isoString = "2021-12-31T23:59:59";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);

        LocalDateTime actualFromString = NumberConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 String should be parsed to the correct LocalDateTime",
                     expectedFromString, actualFromString);
    }
}

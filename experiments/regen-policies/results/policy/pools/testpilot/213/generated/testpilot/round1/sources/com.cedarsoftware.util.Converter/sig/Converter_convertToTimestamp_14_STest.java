package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.sql.Timestamp;
import java.util.Date;
import java.time.*;

import static org.junit.Assert.*;

public class Converter_convertToTimestamp_14_STest {

    @Test
    public void testConvertToTimestamp() {
        // 1. Convert from java.util.Date
        Date date = new Date(1633072800000L); // 2021-10-01T00:00:00Z
        Timestamp tsFromDate = Converter.convertToTimestamp(date);
        assertNotNull("Timestamp from Date should not be null", tsFromDate);
        assertEquals("Timestamp value should match Date epoch millis", date.getTime(), tsFromDate.getTime());

        // 2. Convert from a Long (epoch milliseconds)
        Long epochMillis = 1633072800000L;
        Timestamp tsFromLong = Converter.convertToTimestamp(epochMillis);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp value should match Long epoch millis", epochMillis.longValue(), tsFromLong.getTime());

        // 3. Convert from an ISO‑8601 String
        String isoString = "2021-10-01T12:34:56.789Z";
        Timestamp tsFromString = Converter.convertToTimestamp(isoString);
        assertNotNull("Timestamp from String should not be null", tsFromString);
        Instant instantFromString = Instant.parse(isoString);
        assertEquals("Timestamp value should match parsed Instant millis",
                instantFromString.toEpochMilli(), tsFromString.getTime());

        // 4. Convert from java.time.LocalDateTime (system default zone)
        LocalDateTime ldt = LocalDateTime.of(2021, 10, 2, 3, 4, 5, 6_000_000); // 6 ms
        Timestamp tsFromLdt = Converter.convertToTimestamp(ldt);
        assertNotNull("Timestamp from LocalDateTime should not be null", tsFromLdt);
        ZonedDateTime zdt = ldt.atZone(ZoneId.systemDefault());
        assertEquals("Timestamp value should match LocalDateTime at system default zone",
                zdt.toInstant().toEpochMilli(), tsFromLdt.getTime());

        // 5. Convert from null – should return null (convention used by Converter)
        assertNull("Timestamp from null should be null", Converter.convertToTimestamp(null));
    }
}

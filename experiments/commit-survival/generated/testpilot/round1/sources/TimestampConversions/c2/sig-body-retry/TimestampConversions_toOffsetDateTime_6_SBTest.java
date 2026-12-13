package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;

public class TimestampConversions_toOffsetDateTime_6_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a known Timestamp
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-02T15:30:45Z"));

        // Expected OffsetDateTime using the system default ZoneId (the method falls back to this when no Converter is supplied)
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(ts.toInstant(), ZoneId.systemDefault());
        OffsetDateTime expected = expectedZdt.toOffsetDateTime();

        // Act – invoke the method under test with a null Converter (no Options available)
        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, null);

        // Assert – the result must match the expected value
        assertEquals("OffsetDateTime conversion did not match expected value", expected, actual);
    }
}

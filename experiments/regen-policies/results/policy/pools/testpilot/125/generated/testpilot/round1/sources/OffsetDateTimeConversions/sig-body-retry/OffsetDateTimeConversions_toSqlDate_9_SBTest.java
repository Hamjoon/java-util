package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;

import java.sql.Date;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toSqlDate_9_SBTest {

    @Test
    public void testToSqlDate() {
        // Given a known epoch millisecond value (2021-06-01T00:00:00Z)
        long epochMillis = 1622505600000L; // 2021-06-01 00:00:00 UTC

        // Convert the epoch millis to an OffsetDateTime (UTC)
        OffsetDateTime offsetDateTime = OffsetDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneOffset.UTC);

        // When converting the OffsetDateTime to java.sql.Date via the static method
        Date sqlDate = OffsetDateTimeConversions.toSqlDate(offsetDateTime, null);

        // Then the resulting java.sql.Date should contain the exact same millisecond value
        assertNotNull("Resulting Date should not be null", sqlDate);
        assertEquals("The sqlDate should represent the same epoch milliseconds as the input",
                     epochMillis, sqlDate.getTime());
    }
}

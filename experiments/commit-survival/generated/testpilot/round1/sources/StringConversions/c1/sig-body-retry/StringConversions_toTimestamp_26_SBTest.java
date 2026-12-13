package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class StringConversions_toTimestamp_26_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange – a real Converter instance (the library’s default implementation)
        Converter converter = new Converter(new ConverterOptions());

        // 1. Null input should return null
        assertNull("Null input must produce null Timestamp", StringConversions.toTimestamp(null, converter));

        // 2. java.util.Date conversion
        Date date = new Date(123_456_789L);
        Timestamp tsFromDate = StringConversions.toTimestamp(date, converter);
        assertNotNull("Timestamp from Date should not be null", tsFromDate);
        assertEquals("Timestamp from Date must have same epoch millis as Date",
                date.getTime(), tsFromDate.getTime());

        // 3. java.time.Instant conversion
        Instant instant = Instant.ofEpochMilli(987_654_321L);
        Timestamp tsFromInstant = StringConversions.toTimestamp(instant, converter);
        assertNotNull("Timestamp from Instant should not be null", tsFromInstant);
        assertEquals("Timestamp from Instant must have same epoch millis as Instant",
                instant.toEpochMilli(), tsFromInstant.getTime());

        // 4. java.sql.Timestamp conversion (should be identity)
        Timestamp originalTs = new Timestamp(555_555_555L);
        Timestamp tsFromTimestamp = StringConversions.toTimestamp(originalTs, converter);
        assertNotNull("Timestamp from Timestamp should not be null", tsFromTimestamp);
        assertEquals("Timestamp from Timestamp must preserve the same epoch millis",
                originalTs.getTime(), tsFromTimestamp.getTime());
    }
}

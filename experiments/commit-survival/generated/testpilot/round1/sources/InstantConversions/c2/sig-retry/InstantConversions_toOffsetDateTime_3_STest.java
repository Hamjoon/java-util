package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class InstantConversions_toOffsetDateTime_3_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a Converter instance (the library’s default implementation)
        ConverterOptions options = new ConverterOptions();          // default options
        Converter converter = new Converter(options);              // construct with options

        // 1. Convert from an Instant
        Instant now = Instant.now();
        OffsetDateTime fromInstant = InstantConversions.toOffsetDateTime(now, converter);
        assertNotNull("Conversion from Instant should not be null", fromInstant);
        assertEquals("Instant conversion must preserve the exact instant", now, fromInstant.toInstant());

        // 2. Convert from a Long representing epoch milliseconds
        long epochMilli = now.toEpochMilli();
        OffsetDateTime fromLong = InstantConversions.toOffsetDateTime(epochMilli, converter);
        assertNotNull("Conversion from Long should not be null", fromLong);
        assertEquals("Long conversion must preserve the exact instant", now, fromLong.toInstant());

        // 3. Convert from an ISO‑8601 String
        String isoString = now.toString(); // e.g. "2023-08-23T12:34:56.789Z"
        OffsetDateTime fromString = InstantConversions.toOffsetDateTime(isoString, converter);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("String conversion must preserve the exact instant", now, fromString.toInstant());

        // 4. Convert from a java.util.Date
        Date date = Date.from(now);
        OffsetDateTime fromDate = InstantConversions.toOffsetDateTime(date, converter);
        assertNotNull("Conversion from Date should not be null", fromDate);
        assertEquals("Date conversion must preserve the exact instant", now, fromDate.toInstant());

        // 5. Convert from null – should return null
        assertNull("Conversion of null should return null", InstantConversions.toOffsetDateTime(null, converter));
    }
}

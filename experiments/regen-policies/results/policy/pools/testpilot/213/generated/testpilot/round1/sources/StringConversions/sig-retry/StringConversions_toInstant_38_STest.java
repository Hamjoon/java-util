package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

public class StringConversions_toInstant_38_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter that returns a non‑null ConverterOptions
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = new ConverterOptions();          // default options are sufficient for the test
        when(converter.getOptions()).thenReturn(options);

        // 1. ISO‑8601 string
        String isoString = "2023-01-01T12:34:56Z";
        Instant expectedFromString = Instant.parse(isoString);
        Instant actualFromString = StringConversions.toInstant(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed to the correct Instant",
                     expectedFromString, actualFromString);

        // 2. Epoch milliseconds as Long
        Long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Instant expectedFromLong = Instant.ofEpochMilli(epochMillis);
        Instant actualFromLong = StringConversions.toInstant(epochMillis, converter);
        assertEquals("Long epoch milliseconds should be converted to the correct Instant",
                     expectedFromLong, actualFromLong);

        // 3. java.util.Date instance
        Date date = new Date(0L); // 1970‑01‑01T00:00:00Z
        Instant expectedFromDate = Instant.EPOCH;
        Instant actualFromDate = StringConversions.toInstant(date, converter);
        assertEquals("Date instance should be converted to the correct Instant",
                     expectedFromDate, actualFromDate);

        // 4. Null input should return null
        assertNull("Null input must return null", StringConversions.toInstant(null, converter));
    }
}

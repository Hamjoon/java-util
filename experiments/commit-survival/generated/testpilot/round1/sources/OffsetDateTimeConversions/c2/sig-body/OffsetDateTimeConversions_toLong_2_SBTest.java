package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_SBTest {

    @Test
    public void testToLong() {
        // Arrange – a mock Converter (the method under test does not invoke it for the
        // supported source types, but the signature requires a non‑null instance).
        Converter converter = Mockito.mock(Converter.class);

        // 1️⃣ OffsetDateTime input
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_000_000,   // hour, minute, second, nanosecond
                ZoneOffset.UTC);           // UTC offset
        long expectedEpochMilli = odt.toInstant().toEpochMilli();

        long actualFromOffsetDateTime = OffsetDateTimeConversions.toLong(odt, converter);
        assertEquals("Conversion from OffsetDateTime should yield the correct epoch milli",
                expectedEpochMilli, actualFromOffsetDateTime);

        // 2️⃣ java.util.Date input (Date stores epoch milli directly)
        Date date = new Date(expectedEpochMilli);
        long actualFromDate = OffsetDateTimeConversions.toLong(date, converter);
        assertEquals("Conversion from java.util.Date should yield the same epoch milli",
                expectedEpochMilli, actualFromDate);

        // 3️⃣ ISO‑8601 String input (e.g., \"2023-05-10T12:34:56.123Z\")
        String isoString = odt.toString(); // produces an ISO‑8601 representation with offset
        long actualFromString = OffsetDateTimeConversions.toLong(isoString, converter);
        assertEquals("Conversion from ISO‑8601 String should yield the same epoch milli",
                expectedEpochMilli, actualFromString);
    }
}

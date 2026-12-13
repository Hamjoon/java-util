package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

public class ZonedDateTimeConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // Arrange: a known instant and a ZonedDateTime in UTC
        long expectedEpochMilli = 1_617_283_945_123L; // arbitrary epoch millis
        Instant instant = Instant.ofEpochMilli(expectedEpochMilli);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.of("UTC"));

        // Act: convert the ZonedDateTime to a long using the static method
        Converter converter = new Converter(new ConverterOptions());
        long actual = ZonedDateTimeConversions.toLong(zdt, converter);

        // Assert: the returned value matches the original epoch milliseconds
        assertEquals("ZonedDateTime should be converted to its epoch milli value",
                     expectedEpochMilli, actual);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link ZonedDateTimeConversions#toInstant(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange – a mock Converter (not used by the implementation for the tested inputs)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Test conversion from ZonedDateTime
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 30, 45, 0, ZoneId.of("UTC"));
        Instant expectedFromZdt = zdt.toInstant();
        Instant actualFromZdt = ZonedDateTimeConversions.toInstant(zdt, mockConverter);
        assertEquals("Instant derived from ZonedDateTime should match", expectedFromZdt, actualFromZdt);

        // 2. Test conversion from java.util.Date
        Date date = new Date(); // current moment
        Instant expectedFromDate = date.toInstant();
        Instant actualFromDate = ZonedDateTimeConversions.toInstant(date, mockConverter);
        assertEquals("Instant derived from java.util.Date should match", expectedFromDate, actualFromDate);

        // 3. Test conversion from epoch milliseconds (Long)
        long epochMillis = 1_600_000_000_000L; // a fixed point in time
        Instant expectedFromLong = Instant.ofEpochMilli(epochMillis);
        Instant actualFromLong = ZonedDateTimeConversions.toInstant(epochMillis, mockConverter);
        assertEquals("Instant derived from epoch milliseconds should match", expectedFromLong, actualFromLong);
    }
}

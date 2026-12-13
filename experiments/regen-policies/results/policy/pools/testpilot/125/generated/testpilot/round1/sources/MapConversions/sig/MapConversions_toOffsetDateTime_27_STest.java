package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toOffsetDateTime(Object, Converter)}.
 */
public class MapConversions_toOffsetDateTime_27_STest {

    @Test
    public void testToOffsetDateTime() {
        // Create a mock Converter – the current implementation of toOffsetDateTime does not
        // invoke any methods on the Converter for the types we are testing, but the argument
        // is required by the method signature.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Convert from java.util.Date (epoch milliseconds)
        Date date = new Date(1609459200000L); // 2021‑01‑01T00:00:00Z
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(date.toInstant(), ZoneOffset.UTC);
        OffsetDateTime actualFromDate = MapConversions.toOffsetDateTime(date, converter);
        assertEquals("Date should be converted to the correct OffsetDateTime (UTC)", expectedFromDate, actualFromDate);

        // 2. Convert from an ISO‑8601 string containing an explicit offset
        String isoString = "2021-01-01T12:34:56+02:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = MapConversions.toOffsetDateTime(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed to the correct OffsetDateTime", expectedFromString, actualFromString);

        // 3. Pass an OffsetDateTime instance directly – should be returned unchanged (or equal)
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime actualFromOffset = MapConversions.toOffsetDateTime(now, converter);
        assertEquals("Passing an OffsetDateTime should return an equal OffsetDateTime", now, actualFromOffset);

        // 4. Null input should yield null (guard against NPE)
        assertNull("Null input should return null", MapConversions.toOffsetDateTime(null, converter));
    }
}

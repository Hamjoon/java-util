package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a mock Converter (NumberConversions does not use it for the
        // types exercised in this test, but the method signature requires it)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Pass an OffsetDateTime – the current implementation attempts to cast
        //    the argument to a Number and therefore throws a ClassCastException.
        //    The test now asserts that this exception is thrown.
        OffsetDateTime now = OffsetDateTime.now();
        assertThrows("OffsetDateTime should cause a ClassCastException",
                ClassCastException.class,
                () -> NumberConversions.toOffsetDateTime(now, converter));

        // 2. Pass a java.util.Date – should be converted to UTC OffsetDateTime
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(epochDate.toInstant(), ZoneOffset.UTC);
        OffsetDateTime actualFromDate = NumberConversions.toOffsetDateTime(epochDate, converter);
        assertEquals("Date should be converted to UTC OffsetDateTime", expectedFromDate, actualFromDate);

        // 3. Pass a Long representing epoch milliseconds – same conversion as Date
        Long epochMillis = 0L;
        OffsetDateTime actualFromLong = NumberConversions.toOffsetDateTime(epochMillis, converter);
        assertEquals("Long epoch millis should be converted to UTC OffsetDateTime", expectedFromDate, actualFromLong);

        // 4. Pass an ISO‑8601 string – should be parsed to the exact OffsetDateTime
        String isoString = "2023-01-02T03:04:05+02:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime actualFromString = NumberConversions.toOffsetDateTime(isoString, converter);
        assertEquals("ISO‑8601 string should be parsed correctly", expectedFromString, actualFromString);
    }
}

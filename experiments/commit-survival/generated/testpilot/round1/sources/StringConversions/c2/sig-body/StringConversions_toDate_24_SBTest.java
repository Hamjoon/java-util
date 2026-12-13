package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 */
public class StringConversions_toDate_24_SBTest {

    @Test
    public void testToDate() {
        // Create a mock Converter – the implementation of StringConversions does not
        // depend on any specific behaviour of the Converter for the cases we test.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Pass a java.util.Date – the result should be a Date with the same epoch millis.
        Date now = new Date();
        Date fromDate = StringConversions.toDate(now, converter);
        assertNotNull("Result should not be null for a Date input", fromDate);
        assertEquals("Epoch millis should be unchanged when converting a Date", now.getTime(), fromDate.getTime());

        // 2. Pass an ISO‑8601 string – it should be parsed to the correct instant.
        String isoString = "2023-01-02T03:04:05Z";
        Date expectedFromString = Date.from(Instant.parse(isoString));
        Date fromString = StringConversions.toDate(isoString, converter);
        assertNotNull("Result should not be null for a valid ISO‑8601 string", fromString);
        assertEquals("Parsed date should match the expected instant", expectedFromString.getTime(), fromString.getTime());

        // 3. Pass an unparsable string – the method should return null.
        Date fromInvalid = StringConversions.toDate("not-a-date", converter);
        assertNull("Result should be null for an invalid date string", fromInvalid);
    }
}

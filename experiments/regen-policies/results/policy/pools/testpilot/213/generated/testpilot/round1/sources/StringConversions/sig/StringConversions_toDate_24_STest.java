package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toDate(Object, Converter)}.
 */
public class StringConversions_toDate_24_STest {

    @Test
    public void testToDate() {
        // 1) Passing a java.util.Date should return an equal Date (same instant)
        Date now = new Date();
        Date resultNow = StringConversions.toDate(now, null);
        assertEquals("Date instance should be returned unchanged", now, resultNow);

        // 2) Passing a Long (epoch milliseconds) should be converted to a Date with the same instant
        long epoch = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Date expectedFromLong = new Date(epoch);
        Date resultFromLong = StringConversions.toDate(epoch, null);
        assertEquals("Long epoch should be converted to the correct Date", expectedFromLong, resultFromLong);

        // 3) Passing an ISO‑8601 date‑time string should be parsed correctly
        String isoString = "2021-01-01T00:00:00Z";
        Date expectedFromString = DateUtilities.parseDate(isoString);
        Date resultFromString = StringConversions.toDate(isoString, null);
        assertEquals("ISO‑8601 string should be parsed to the correct Date", expectedFromString, resultFromString);
    }
}

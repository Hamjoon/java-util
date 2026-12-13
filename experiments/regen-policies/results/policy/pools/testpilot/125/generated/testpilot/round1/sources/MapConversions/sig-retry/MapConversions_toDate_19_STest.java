package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toDate_19_STest {

    @Test
    public void testToDate() {
        // a mock Converter – MapConversions does not need it for the cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Empty map should result in null (the method will look for a "value" key,
        //    find none and ultimately return null)
        Map<String, Object> emptyMap = new HashMap<>();
        assertNull("Empty map should return null", MapConversions.toDate(emptyMap, mockConverter));

        // 2. Passing a Date instance should return the same instance (no conversion)
        Date now = new Date();
        assertSame("Date instance should be returned unchanged", now, MapConversions.toDate(now, mockConverter));

        // 3. Passing a Long (epoch milliseconds) should be converted to a Date with the same epoch
        long epochMillis = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Date expectedFromLong = new Date(epochMillis);
        Date actualFromLong = MapConversions.toDate(epochMillis, mockConverter);
        assertEquals("Long epoch should be converted to the correct Date", expectedFromLong, actualFromLong);

        // 4. Passing an ISO‑8601 date string should be parsed to the same Date as DateUtilities.parseDate
        String isoString = "2021-01-01T00:00:00Z";
        Date expectedFromString = DateUtilities.parseDate(isoString);
        Date actualFromString = MapConversions.toDate(isoString, mockConverter);
        assertEquals("ISO‑8601 string should be parsed to the correct Date", expectedFromString, actualFromString);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toDate_19_STest {

    @Test
    public void testToDate() {
        // 1. Pass a java.util.Date – should be returned unchanged (or equal)
        Date now = new Date();
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put("value", now);
        Date resultFromDate = MapConversions.toDate(dateMap, null);
        assertNotNull("Result should not be null for a Date input", resultFromDate);
        assertEquals("Date input should be returned unchanged", now, resultFromDate);
        // The implementation may return the same instance; allow either case
        assertTrue("Result should be the same instance or equal",
                resultFromDate == now || resultFromDate.equals(now));

        // 2. Pass an ISO‑8601 string – should be parsed to the correct Date
        String isoString = "2021-03-15T12:34:56Z";
        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("value", isoString);
        Date expectedFromString = DateUtilities.parseDate(isoString);
        Date resultFromString = MapConversions.toDate(stringMap, null);
        assertNotNull("Result should not be null for a String input", resultFromString);
        assertEquals("String should be parsed to the correct Date", expectedFromString, resultFromString);

        // 3. Pass a numeric epoch milliseconds – should be converted to the corresponding Date
        long epochMillis = 1620000000000L; // corresponds to 2021‑05‑03T00:00:00Z
        Map<String, Object> longMap = new HashMap<>();
        longMap.put("value", epochMillis);
        Date expectedFromLong = new Date(epochMillis);
        Date resultFromLong = MapConversions.toDate(longMap, null);
        assertNotNull("Result should not be null for a Long input", resultFromLong);
        assertEquals("Long epoch millis should be converted to the correct Date", expectedFromLong, resultFromLong);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toDate_19_STest {

    @Test
    public void testToDate() {
        // Create a mock Converter – the real conversion logic inside MapConversions does not
        // depend on the Converter for the cases we are testing, but the method signature
        // requires a non‑null argument.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Passing a java.util.Date should return the same instance.
        Date now = new Date();
        Date resultFromDate = MapConversions.toDate(now, converter);
        assertSame("When a Date is supplied, the same instance should be returned", now, resultFromDate);

        // 2. Passing a Long (epoch milliseconds) should be converted to a Date with the same epoch.
        long epochMillis = 1609459200000L; // 2021‑01‑01 00:00:00 UTC
        Date expectedFromLong = new Date(epochMillis);
        Date resultFromLong = MapConversions.toDate(Long.valueOf(epochMillis), converter);
        assertEquals("Long epoch milliseconds should be converted to the correct Date", expectedFromLong, resultFromLong);

        // 3. Passing a String that represents a date should be parsed using DateUtilities.
        String dateString = "2022-12-31";
        Date expectedFromString = DateUtilities.parseDate(dateString);
        Date resultFromString = MapConversions.toDate(dateString, converter);
        assertEquals("String date should be parsed correctly", expectedFromString, resultFromString);

        // 4. Passing a CompactLinkedMap with year/month/day entries should be turned into a Date.
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("year", 2020);
        map.put("month", 5);   // June (0‑based month index used by DateUtilities)
        map.put("day", 15);
        // DateUtilities does not expose a createDate(int,int,int) method, so we build the expected
        // Date using the same parsing logic that MapConversions relies on.
        Date expectedFromMap = DateUtilities.parseDate("2020-06-15");
        Date resultFromMap = MapConversions.toDate(map, converter);
        assertEquals("Map with year/month/day should be converted to the correct Date", expectedFromMap, resultFromMap);
    }
}

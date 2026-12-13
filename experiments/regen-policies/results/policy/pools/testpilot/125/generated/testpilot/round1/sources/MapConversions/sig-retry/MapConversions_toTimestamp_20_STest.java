package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toTimestamp_20_STest {

    @Test
    public void testToTimestamp() {
        // -------------------------------------------------
        // 1) Convert a java.util.Date to java.sql.Timestamp
        // -------------------------------------------------
        long epochMillis = 1622548800123L;               // 2021‑06‑01 12:00:00.123 UTC
        Date date = new Date(epochMillis);

        // MapConversions expects a Map representation; the value is stored under the key "value"
        Map<String, Object> dateMap = new HashMap<>();
        dateMap.put("value", date);

        Timestamp tsFromDate = MapConversions.toTimestamp(dateMap, null);
        assertNotNull("Timestamp should not be null when converting from Date", tsFromDate);
        assertEquals("Timestamp should preserve the millisecond value of the Date",
                epochMillis, tsFromDate.getTime());

        // -------------------------------------------------
        // 2) Convert a String representation of a date/time
        // -------------------------------------------------
        String dateString = "2021-06-01 12:00:00.123";

        // DateUtilities parses the same format that MapConversions uses internally
        Date expectedDate = DateUtilities.parseDate(dateString);
        assertNotNull("DateUtilities should be able to parse the test string", expectedDate);

        Map<String, Object> stringMap = new HashMap<>();
        stringMap.put("value", dateString);

        Timestamp tsFromString = MapConversions.toTimestamp(stringMap, null);
        assertNotNull("Timestamp should not be null when converting from String", tsFromString);
        assertEquals("Timestamp parsed from String should match DateUtilities result",
                expectedDate.getTime(), tsFromString.getTime());

        // -------------------------------------------------
        // 3) When the source object cannot be handled directly,
        //    the supplied Converter must be invoked.
        // -------------------------------------------------
        Object unknownSource = new Object();
        Timestamp expectedTimestamp = new Timestamp(123456789L);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(unknownSource, Timestamp.class)).thenReturn(expectedTimestamp);

        Timestamp tsFromConverter = MapConversions.toTimestamp(unknownSource, mockConverter);
        assertSame("When conversion is delegated, the exact instance from the Converter should be returned",
                expectedTimestamp, tsFromConverter);
        Mockito.verify(mockConverter).convert(unknownSource, Timestamp.class);
    }
}

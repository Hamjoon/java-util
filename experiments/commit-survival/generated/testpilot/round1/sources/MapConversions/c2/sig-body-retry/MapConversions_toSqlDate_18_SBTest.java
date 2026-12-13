package com.cedarsoftware.util.convert;

import org.junit.Test;

import java.sql.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapConversions_toSqlDate_18_SBTest {

    @Test
    public void testToSqlDate() {
        // -----------------------------------------------------------------
        // 1) When the input can be interpreted as an epoch millisecond value,
        //    MapConversions#toSqlDate should return a java.sql.Date that
        //    represents the same instant.
        // -----------------------------------------------------------------
        // 2021‑06‑01T00:00:00Z in epoch milliseconds
        long epochMillis = 1622505600000L;

        // MapConversions expects the value to be supplied inside a Map.
        Map<String, Object> input = new HashMap<>();
        input.put("value", epochMillis);

        Date sqlDate = MapConversions.toSqlDate(input, null);
        assertNotNull("Resulting java.sql.Date should not be null", sqlDate);
        assertEquals("The epoch milliseconds should be preserved in the java.sql.Date",
                epochMillis, sqlDate.getTime());

        // -----------------------------------------------------------------
        // 2) When the input is null, the conversion should also yield null.
        //    This exercises the code path where toEpochMillis returns null
        //    and the fallback fromMap ultimately returns null.
        // -----------------------------------------------------------------
        Date nullResult = MapConversions.toSqlDate(null, null);
        assertNull("Converting a null value should return null", nullResult);
    }
}

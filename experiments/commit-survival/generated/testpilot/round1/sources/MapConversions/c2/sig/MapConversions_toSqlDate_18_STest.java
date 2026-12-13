package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.sql.Date as SqlDate;
import java.time.LocalDate;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 */
public class MapConversions_toSqlDate_18_STest {

    @Test
    public void testToSqlDate() {
        // 1. Convert a java.util.Date – the resulting java.sql.Date should have the same epoch milliseconds.
        Date utilDate = new Date(1_640_995_200_000L); // 2022-01-01T00:00:00Z
        java.sql.Date sqlFromUtil = MapConversions.toSqlDate(utilDate, null);
        assertNotNull("Conversion from java.util.Date returned null", sqlFromUtil);
        assertEquals("Epoch millis differ after conversion from java.util.Date",
                utilDate.getTime(), sqlFromUtil.getTime());

        // 2. Convert a java.time.LocalDate – the resulting java.sql.Date should match the LocalDate value.
        LocalDate localDate = LocalDate.of(2023, 3, 15);
        java.sql.Date sqlFromLocal = MapConversions.toSqlDate(localDate, null);
        assertNotNull("Conversion from LocalDate returned null", sqlFromLocal);
        assertEquals("java.sql.Date does not match LocalDate value",
                java.sql.Date.valueOf(localDate), sqlFromLocal);

        // 3. Convert a String in ISO‑8601 format – the resulting java.sql.Date should represent that date.
        String isoString = "2024-07-04";
        java.sql.Date sqlFromString = MapConversions.toSqlDate(isoString, null);
        assertNotNull("Conversion from ISO‑8601 String returned null", sqlFromString);
        assertEquals("java.sql.Date does not match ISO‑8601 String value",
                java.sql.Date.valueOf(isoString), sqlFromString);
    }
}

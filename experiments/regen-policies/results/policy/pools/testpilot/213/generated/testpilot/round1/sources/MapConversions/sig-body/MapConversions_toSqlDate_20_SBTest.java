package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.util.Calendar;
import java.time.LocalDate;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 */
public class MapConversions_toSqlDate_20_SBTest {

    @Test
    public void testToSqlDate() {
        // Create a mock Converter – the conversion logic in MapConversions does not rely on it
        // for the simple types we are testing.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. java.util.Date (epoch)
        java.util.Date utilDate = new java.util.Date(0L);
        Date sqlFromUtil = MapConversions.toSqlDate(utilDate, mockConverter);
        assertEquals(new Date(0L), sqlFromUtil);

        // 2. java.time.LocalDate
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        Date sqlFromLocal = MapConversions.toSqlDate(localDate, mockConverter);
        assertEquals(Date.valueOf(localDate), sqlFromLocal);

        // 3. String in ISO-8601 format
        String isoString = "2021-12-31";
        Date sqlFromString = MapConversions.toSqlDate(isoString, mockConverter);
        assertEquals(Date.valueOf(isoString), sqlFromString);

        // 4. Null input should return null
        assertNull(MapConversions.toSqlDate(null, mockConverter));
    }
}

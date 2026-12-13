package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toSqlDate(Object, Converter)}.
 */
public class MapConversions_toSqlDate_20_SBTest {

    @Test
    public void testToSqlDate() {
        // Create a mock Converter – the conversion logic in MapConversions does not rely on it
        // for the simple types we are testing.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Map representation of a date (epoch 1970‑01‑01)
        Map<String, Integer> dateMap = new HashMap<>();
        dateMap.put("year", 1970);
        dateMap.put("month", 1);   // months are 1‑based for java.sql.Date
        dateMap.put("day", 1);
        Date sqlFromMap = MapConversions.toSqlDate(dateMap, mockConverter);
        assertEquals(new Date(0L), sqlFromMap);

        // 2. java.time.LocalDate
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        Date sqlFromLocal = MapConversions.toSqlDate(localDate, mockConverter);
        assertEquals(Date.valueOf(localDate), sqlFromLocal);

        // 3. String in ISO‑8601 format
        String isoString = "2021-12-31";
        Date sqlFromString = MapConversions.toSqlDate(isoString, mockConverter);
        assertEquals(Date.valueOf(isoString), sqlFromString);

        // 4. Null input should return null
        assertNull(MapConversions.toSqlDate(null, mockConverter));
    }
}

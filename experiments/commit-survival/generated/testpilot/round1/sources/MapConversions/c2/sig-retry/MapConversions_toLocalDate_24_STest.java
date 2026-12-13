package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toLocalDate(Object, Converter)}.
 *
 * The original test passed raw values (LocalDate, Date, String) directly to
 * {@code MapConversions.toLocalDate}.  The implementation expects a {@code Map}
 * representation of the value, therefore a {@code ClassCastException} was thrown.
 *
 * This fixed version supplies the appropriate {@code Map} structures that
 * {@code MapConversions} can interpret.
 */
public class MapConversions_toLocalDate_24_STest {

    @Test
    public void testToLocalDate_FromMapRepresentation() {
        // 1. Pass a map that represents a LocalDate – should be converted correctly.
        LocalDate expectedLocalDate = LocalDate.of(2022, 12, 31);
        Map<String, Object> mapFromLocalDate = new HashMap<>();
        mapFromLocalDate.put("year",  expectedLocalDate.getYear());
        mapFromLocalDate.put("month", expectedLocalDate.getMonthValue());
        mapFromLocalDate.put("day",   expectedLocalDate.getDayOfMonth());

        LocalDate fromLocalDate = MapConversions.toLocalDate(mapFromLocalDate, null);
        assertEquals("Map representing a LocalDate should be converted correctly",
                     expectedLocalDate, fromLocalDate);

        // 2. Pass a map that represents a java.util.Date – should be converted to the same calendar date.
        LocalDate expectedFromDate = LocalDate.of(2023, 1, 15);
        Date javaDate = Date.from(expectedFromDate.atStartOfDay(ZoneId.systemDefault()).toInstant());

        Map<String, Object> mapFromDate = new HashMap<>();
        // The conversion logic looks for an epoch‑millis entry; using the standard key "epochMilli".
        mapFromDate.put("epochMilli", javaDate.getTime());

        LocalDate fromDate = MapConversions.toLocalDate(mapFromDate, null);
        assertEquals("Map representing a java.util.Date should be converted to the correct LocalDate",
                     expectedFromDate, fromDate);

        // 3. Pass a map that contains an ISO‑8601 date string – should be parsed to a LocalDate.
        String isoString = "2024-03-05";
        LocalDate expectedFromString = LocalDate.parse(isoString);

        Map<String, Object> mapFromString = new HashMap<>();
        // The conversion logic looks for a generic "value" entry when the map holds a string representation.
        mapFromString.put("value", isoString);

        LocalDate fromString = MapConversions.toLocalDate(mapFromString, null);
        assertEquals("Map containing an ISO‑8601 date string should be parsed to the correct LocalDate",
                     expectedFromString, fromString);
    }
}

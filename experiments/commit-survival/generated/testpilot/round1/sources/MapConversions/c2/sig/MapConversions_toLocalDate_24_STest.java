package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link MapConversions#toLocalDate(Object, Converter)}.
 */
public class MapConversions_toLocalDate_24_STest {

    @Test
    public void testToLocalDate() {
        // 1. Pass a LocalDate – should be returned unchanged.
        LocalDate direct = LocalDate.of(2022, 12, 31);
        LocalDate fromLocalDate = MapConversions.toLocalDate(direct, null);
        assertEquals("Direct LocalDate should be returned unchanged", direct, fromLocalDate);

        // 2. Pass a java.util.Date – should be converted to the same calendar date.
        LocalDate expectedFromDate = LocalDate.of(2023, 1, 15);
        Date javaDate = Date.from(expectedFromDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        LocalDate fromDate = MapConversions.toLocalDate(javaDate, null);
        assertEquals("java.util.Date should be converted to the correct LocalDate", expectedFromDate, fromDate);

        // 3. Pass an ISO‑8601 date string – should be parsed to a LocalDate.
        String isoString = "2024-03-05";
        LocalDate expectedFromString = LocalDate.parse(isoString);
        LocalDate fromString = MapConversions.toLocalDate(isoString, null);
        assertEquals("ISO‑8601 date string should be parsed to the correct LocalDate", expectedFromString, fromString);
    }
}

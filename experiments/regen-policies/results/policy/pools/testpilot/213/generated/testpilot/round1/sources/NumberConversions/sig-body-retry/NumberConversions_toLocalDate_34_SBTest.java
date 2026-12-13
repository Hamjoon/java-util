package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Date;

import static org.junit.Assert.*;

public class NumberConversions_toLocalDate_34_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a real Converter instance from the library
        Converter converter = new Converter(new ConverterOptions());

        // 1. Input is already a LocalDate – should be returned unchanged
        LocalDate expected = LocalDate.of(2020, 1, 15);
        assertEquals(expected, NumberConversions.toLocalDate(expected, converter));

        // 2. Input is a java.util.Date (midnight UTC) – should be converted to the same LocalDate
        Date utilDate = Date.from(LocalDate.of(2020, 1, 15)
                .atStartOfDay(ZoneOffset.UTC).toInstant());
        assertEquals(expected, NumberConversions.toLocalDate(utilDate, converter));

        // 3. Input is a java.time.ZonedDateTime – should be reduced to its LocalDate part
        ZonedDateTime zoned = ZonedDateTime.of(2020, 1, 15, 10, 30, 0, 0, ZoneOffset.ofHours(-5));
        assertEquals(expected, NumberConversions.toLocalDate(zoned, converter));

        // 4. Input is a String in ISO‑8601 format – should be parsed to the correct LocalDate
        String isoString = "2020-01-15";
        assertEquals(expected, NumberConversions.toLocalDate(isoString, converter));

        // 5. Input is null – the method should return null (consistent with typical conversion utilities)
        assertNull(NumberConversions.toLocalDate(null, converter));
    }
}

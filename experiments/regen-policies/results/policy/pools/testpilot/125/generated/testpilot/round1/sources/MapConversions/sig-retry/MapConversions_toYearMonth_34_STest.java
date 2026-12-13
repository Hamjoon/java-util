package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.time.YearMonth;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class MapConversions_toYearMonth_34_STest {

    @Test
    public void testToYearMonth() {
        // Arrange – a real Converter instance (the library’s default implementation)
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert from a correctly‑formatted String
        Object fromString = "2023-07";
        YearMonth ymFromString = MapConversions.toYearMonth(fromString, converter);
        assertEquals(YearMonth.of(2023, 7), ymFromString);

        // 2. Pass an existing YearMonth – should be returned unchanged (same instance)
        YearMonth original = YearMonth.of(2021, 5);
        YearMonth ymFromYearMonth = MapConversions.toYearMonth(original, converter);
        assertSame("When the source is already a YearMonth the same instance should be returned",
                original, ymFromYearMonth);

        // 3. Convert from a LocalDate – only the year‑month part is relevant
        LocalDate localDate = LocalDate.of(2020, 3, 15);
        YearMonth ymFromLocalDate = MapConversions.toYearMonth(localDate, converter);
        assertEquals(YearMonth.of(2020, 3), ymFromLocalDate);

        // 4. Convert from a java.util.Date – uses the system default time‑zone
        Date date = Date.from(Instant.parse("2022-11-04T10:15:30Z"));
        YearMonth ymFromDate = MapConversions.toYearMonth(date, converter);
        assertEquals(YearMonth.of(2022, 11), ymFromDate);

        // 5. Null input should yield null output
        assertNull("Null input must produce null output", MapConversions.toYearMonth(null, converter));

        // 6. Invalid format – expect an IllegalArgumentException (or a subclass thereof)
        try {
            MapConversions.toYearMonth("invalid‑format", converter);
            fail("Expected an exception for an unparsable string");
        } catch (Exception e) {
            // The exact exception type is not critical for this test; we only need to know that
            // conversion failed.
            assertTrue("Exception should be a kind of IllegalArgumentException",
                    e instanceof IllegalArgumentException);
        }
    }
}

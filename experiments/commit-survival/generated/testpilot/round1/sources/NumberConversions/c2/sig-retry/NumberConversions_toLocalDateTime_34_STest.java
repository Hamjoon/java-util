package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toLocalDateTime(Object, Converter)}.
 */
public class NumberConversions_toLocalDateTime_34_STest {

    @Test
    public void testToLocalDateTime() {
        // -------------------------------------------------
        // 1. java.util.Date (as epoch milliseconds) -> LocalDateTime
        // -------------------------------------------------
        long epochMilli = 1672614245000L; // 2023‑01‑02T03:04:05Z
        Date date = new Date(epochMilli);
        // NumberConversions expects a Number for epoch‑millis conversion, so we pass the long value.
        LocalDateTime expectedFromDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli),
                                                                 ZoneId.systemDefault());
        LocalDateTime actualFromDate = NumberConversions.toLocalDateTime(date.getTime(), null);
        assertEquals("Date (epoch millis) should be converted to the correct LocalDateTime",
                     expectedFromDate, actualFromDate);

        // -------------------------------------------------
        // 2. java.time.LocalDate -> LocalDateTime (start of day)
        // -------------------------------------------------
        LocalDate localDate = LocalDate.of(2023, 1, 2);
        LocalDateTime expectedFromLocalDate = localDate.atStartOfDay();
        LocalDateTime actualFromLocalDate = NumberConversions.toLocalDateTime(localDate, null);
        assertEquals("LocalDate should be converted to start‑of‑day LocalDateTime",
                     expectedFromLocalDate, actualFromLocalDate);

        // -------------------------------------------------
        // 3. java.time.LocalDateTime -> LocalDateTime (identity)
        // -------------------------------------------------
        LocalDateTime originalLdt = LocalDateTime.of(2023, 1, 2, 3, 4, 5);
        LocalDateTime actualFromLdt = NumberConversions.toLocalDateTime(originalLdt, null);
        assertSame("LocalDateTime should be returned unchanged", originalLdt, actualFromLdt);

        // -------------------------------------------------
        // 4. java.lang.String (ISO‑8601) -> LocalDateTime
        // -------------------------------------------------
        String isoString = "2023-01-02T03:04:05";
        LocalDateTime expectedFromString = LocalDateTime.parse(isoString);
        LocalDateTime actualFromString = NumberConversions.toLocalDateTime(isoString, null);
        assertEquals("ISO‑8601 String should be parsed to the correct LocalDateTime",
                     expectedFromString, actualFromString);

        // -------------------------------------------------
        // 5. java.lang.Number (epoch milliseconds) -> LocalDateTime
        // -------------------------------------------------
        Long epochMilliNumber = epochMilli; // same moment as the Date above
        LocalDateTime expectedFromNumber = expectedFromDate;
        LocalDateTime actualFromNumber = NumberConversions.toLocalDateTime(epochMilliNumber, null);
        assertEquals("Number (epoch millis) should be converted to the correct LocalDateTime",
                     expectedFromNumber, actualFromNumber);

        // -------------------------------------------------
        // 6. null input -> null output
        // -------------------------------------------------
        assertNull("null input should return null", NumberConversions.toLocalDateTime(null, null));
    }
}

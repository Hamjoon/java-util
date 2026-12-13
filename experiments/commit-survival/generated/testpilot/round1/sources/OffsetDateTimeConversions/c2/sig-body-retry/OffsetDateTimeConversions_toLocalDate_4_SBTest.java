package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalDate_4_SBTest {

    @Test
    public void testToLocalDate() {
        // 1. Null input should throw NullPointerException (current implementation does not return null)
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toLocalDate(null, null));

        // 2. Direct OffsetDateTime instance – the date part must be extracted unchanged
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2021, 5, 20, 13, 45, 0, 0,
                ZoneOffset.ofHours(-5));
        LocalDate expectedFromOffset = LocalDate.of(2021, 5, 20);
        assertEquals(expectedFromOffset,
                OffsetDateTimeConversions.toLocalDate(offsetDateTime, null));

        // 3. ISO‑8601 string containing an offset – the method should parse it and return the correct LocalDate
        String isoString = "2022-12-31T23:59:59+01:00";
        LocalDate expectedFromString = LocalDate.of(2022, 12, 31);
        assertEquals(expectedFromString,
                OffsetDateTimeConversions.toLocalDate(isoString, null));
    }
}

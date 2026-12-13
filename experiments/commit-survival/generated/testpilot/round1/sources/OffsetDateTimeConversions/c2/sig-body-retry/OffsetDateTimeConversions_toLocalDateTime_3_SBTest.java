package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // -------------------------------------------------
        // 1. Convert from an ISO‑8601 string that contains an offset.
        // -------------------------------------------------
        String isoString = "2023-08-15T12:34:56+02:00";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 8, 15, 12, 34, 56);

        // The conversion method expects an OffsetDateTime (or something the Converter can turn into one).
        // Parse the string to an OffsetDateTime before invoking the method.
        OffsetDateTime parsedOffsetDateTime = OffsetDateTime.parse(isoString);

        // a mock Converter is supplied – the conversion logic for a String does not need it,
        // but the method signature requires a non‑null argument.
        Converter mockConverter = Mockito.mock(Converter.class);

        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(parsedOffsetDateTime, mockConverter);
        assertEquals("String conversion should drop the offset and keep the local date‑time",
                     expectedFromString, actualFromString);

        // -------------------------------------------------
        // 2. Convert from an OffsetDateTime instance.
        // -------------------------------------------------
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2021, 5, 10, 9, 15, 30, 0,
                                                          ZoneOffset.ofHours(-5));
        LocalDateTime expectedFromOffset = offsetDateTime.toLocalDateTime();

        LocalDateTime actualFromOffset = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, mockConverter);
        assertEquals("OffsetDateTime conversion should return its embedded LocalDateTime",
                     expectedFromOffset, actualFromOffset);
    }
}

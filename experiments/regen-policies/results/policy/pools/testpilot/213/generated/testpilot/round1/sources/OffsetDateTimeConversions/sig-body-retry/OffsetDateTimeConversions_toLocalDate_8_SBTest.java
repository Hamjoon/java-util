package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDate_8_SBTest {

    @Test
    public void testToLocalDate() {
        // -------------------------------------------------
        // 1. Convert from an ISO‑8601 string containing an offset
        // -------------------------------------------------
        String isoString = "2023-05-15T10:15:30+02:00";

        // Mock a Converter that knows how to turn the string into an OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetDateTime expectedOffset = OffsetDateTime.parse(isoString);
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class))
               .thenReturn(expectedOffset);

        LocalDate resultFromString = OffsetDateTimeConversions.toLocalDate(isoString, mockConverter);
        assertEquals(LocalDate.of(2023, 5, 15), resultFromString);

        // -------------------------------------------------
        // 2. Convert directly from an OffsetDateTime instance
        // -------------------------------------------------
        OffsetDateTime offsetDt = OffsetDateTime.parse("1999-12-31T23:59:59-05:00");
        // The conversion path for an OffsetDateTime does not need the Converter,
        // but we still pass a mock to satisfy the method signature.
        LocalDate resultFromOffset = OffsetDateTimeConversions.toLocalDate(offsetDt, mockConverter);
        assertEquals(LocalDate.of(1999, 12, 31), resultFromOffset);
    }
}

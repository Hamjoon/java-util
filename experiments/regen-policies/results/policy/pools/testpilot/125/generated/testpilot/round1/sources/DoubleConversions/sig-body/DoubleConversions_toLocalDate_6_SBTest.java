package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link DoubleConversions#toLocalDate(Object, Converter)}.
 */
public class DoubleConversions_toLocalDate_6_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (the implementation under test does not use it for the
        // supplied types, but the signature requires a non‑null instance).
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Verify conversion from a ZonedDateTime – the LocalDate part should be extracted.
        ZonedDateTime zoned = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0,
                ZoneId.of("America/New_York"));
        LocalDate expectedFromZoned = LocalDate.of(2022, 12, 31);
        LocalDate actualFromZoned = DoubleConversions.toLocalDate(zoned, mockConverter);
        assertEquals("LocalDate extracted from ZonedDateTime is incorrect",
                expectedFromZoned, actualFromZoned);

        // 2️⃣ Verify conversion from a LocalDate – the method should return the same instance.
        LocalDate original = LocalDate.of(2021, 1, 15);
        LocalDate actualFromLocal = DoubleConversions.toLocalDate(original, mockConverter);
        assertEquals("LocalDate passed directly should be returned unchanged",
                original, actualFromLocal);
    }
}

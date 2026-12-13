package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Fixed test for {@link DateConversions#toLocalDate(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the
 * {@code Converter} mock returned {@code null} for {@code getOptions()}, and
 * {@code DateConversions} dereferenced {@code getZoneId()} on that null value.
 *
 * This version supplies a mock {@code ConverterOptions} that returns a valid
 * {@code ZoneId} (UTC) and configures the {@code Converter} mock to return those
 * options. With that in place the conversion logic can execute without error.
 */
public class DateConversions_toLocalDate_12_STest {

    @Test
    public void testToLocalDate() {
        // Arrange ------------------------------------------------------------
        // Known instant representing 2023‑01‑15 00:00:00 UTC
        Instant instant = Instant.parse("2023-01-15T00:00:00Z");
        Date utilDate = Date.from(instant);
        LocalDate expected = LocalDate.of(2023, 1, 15);

        // Mock Converter and its options so that getZoneId() is non‑null
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act ----------------------------------------------------------------
        LocalDate fromUtilDate = DateConversions.toLocalDate(utilDate, mockConverter);
        LocalDate fromLocalDate = DateConversions.toLocalDate(expected, mockConverter);

        // Assert -------------------------------------------------------------
        assertEquals(
                "Conversion from java.util.Date should yield the correct LocalDate",
                expected,
                fromUtilDate);

        // When the source is already a LocalDate the method should return the
        // same instance (no conversion performed).
        assertSame(
                "Passing a LocalDate should return the same instance",
                expected,
                fromLocalDate);
    }
}

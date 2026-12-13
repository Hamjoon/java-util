package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toYearMonth(Object, Converter)}.
 */
public class DateConversions_toYearMonth_17_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange: a known instant (2023‑05‑15T12:34:56Z)
        Instant instant = Instant.parse("2023-05-15T12:34:56Z");
        Date date = Date.from(instant);

        // Mock the Converter and its Options to return UTC zone
        Converter mockConverter = Mockito.mock(Converter.class);
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act
        YearMonth result = DateConversions.toYearMonth(date, mockConverter);

        // Assert
        YearMonth expected = YearMonth.of(2023, 5);
        assertEquals("The YearMonth derived from the Date should match the expected year and month",
                     expected, result);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.time.YearMonth;
import static org.mockito.Mockito.*;

public class OffsetDateTimeConversions_toYearMonth_17_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange: an OffsetDateTime that will cross a day boundary when converted to UTC
        OffsetDateTime source = OffsetDateTime.of(2023, 5, 1, 1, 0, 0, 0, ZoneOffset.ofHours(2));

        // Mock the Converter and its Options to return UTC as the target ZoneId
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the conversion
        YearMonth result = OffsetDateTimeConversions.toYearMonth(source, mockConverter);

        // Assert: the instant 2023‑05‑01T01:00+02:00 is 2023‑04‑30T23:00Z, so YearMonth should be 2023‑04
        YearMonth expected = YearMonth.of(2023, 4);
        assertEquals("YearMonth conversion did not produce the expected value", expected, result);
    }
}

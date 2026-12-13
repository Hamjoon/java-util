package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;

import java.time.*;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toOffsetDateTime_2_STest {

    /**
     * Helper that creates a mock {@link Converter} whose {@link Converter#getOptions()}
     * returns a {@link ConverterOptions} that supplies a non‑null {@link ZoneId}.
     *
     * @return a fully stubbed {@link Converter}
     */
    private static Converter mockConverterWithZone() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        // Use UTC for deterministic behaviour in the tests
        when(options.getTimeZone()).thenReturn(ZoneId.of("UTC"));
        when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------------
        // 1. Null input should return null
        // --------------------------------------------------------------------
        Converter dummyConverter = mockConverterWithZone();
        assertNull(LocalDateTimeConversions.toOffsetDateTime(null, dummyConverter));

        // --------------------------------------------------------------------
        // 2. Input already an OffsetDateTime should be returned unchanged
        // --------------------------------------------------------------------
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime resultFromOffset = LocalDateTimeConversions.toOffsetDateTime(now, dummyConverter);
        assertSame("When the source is already an OffsetDateTime the same instance must be returned", now, resultFromOffset);

        // --------------------------------------------------------------------
        // 3. LocalDateTime should be converted to OffsetDateTime using UTC offset
        // --------------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
        OffsetDateTime expectedFromLdt = ldt.atOffset(ZoneOffset.UTC);
        OffsetDateTime resultFromLdt = LocalDateTimeConversions.toOffsetDateTime(ldt, dummyConverter);
        assertEquals("LocalDateTime must be converted to OffsetDateTime with UTC offset", expectedFromLdt, resultFromLdt);

        // --------------------------------------------------------------------
        // 4. A well‑formed ISO‑8601 string should be parsed directly
        // --------------------------------------------------------------------
        String isoString = "2023-05-10T12:30:45+02:00";
        OffsetDateTime expectedFromString = OffsetDateTime.parse(isoString);
        OffsetDateTime resultFromString = LocalDateTimeConversions.toOffsetDateTime(isoString, dummyConverter);
        assertEquals("ISO‑8601 string must be parsed to the correct OffsetDateTime", expectedFromString, resultFromString);

        // --------------------------------------------------------------------
        // 5. An unparsable CharSequence should be delegated to the Converter
        // --------------------------------------------------------------------
        String badString = "not-a-date";
        OffsetDateTime fallbackResult = OffsetDateTime.of(2000, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        Converter mockConverter = mockConverterWithZone();
        when(mockConverter.convert(badString, OffsetDateTime.class)).thenReturn(fallbackResult);

        OffsetDateTime resultFromBadString = LocalDateTimeConversions.toOffsetDateTime(badString, mockConverter);
        assertEquals("When parsing fails the Converter must supply the result", fallbackResult, resultFromBadString);
        verify(mockConverter, times(1)).convert(badString, OffsetDateTime.class);
    }
}

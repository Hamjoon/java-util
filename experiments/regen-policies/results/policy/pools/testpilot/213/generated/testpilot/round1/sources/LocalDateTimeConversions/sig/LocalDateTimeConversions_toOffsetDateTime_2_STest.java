package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateTimeConversions_toOffsetDateTime_2_STest {

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------------
        // 1. Null input should return null
        // --------------------------------------------------------------------
        Converter dummyConverter = mock(Converter.class);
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
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(badString, OffsetDateTime.class)).thenReturn(fallbackResult);

        OffsetDateTime resultFromBadString = LocalDateTimeConversions.toOffsetDateTime(badString, mockConverter);
        assertEquals("When parsing fails the Converter must supply the result", fallbackResult, resultFromBadString);
        verify(mockConverter, times(1)).convert(badString, OffsetDateTime.class);
    }
}

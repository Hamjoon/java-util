package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.MonthDay;
import java.time.ZoneId;

public class StringConversions_toMonthDay_21_SBTest {

    private Converter mockConverterWithUtc() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        return converter;
    }

    @Test
    public void testToMonthDayValidInputs() {
        Converter converter = mockConverterWithUtc();

        // 1. Direct ISO‑8601 MonthDay parsing (MonthDay.parse succeeds)
        MonthDay mdIso = StringConversions.toMonthDay("2023-04-15", converter);
        assertEquals(MonthDay.of(4, 15), mdIso);

        // 2. Regex fallback (MM_DD pattern) – e.g. "04-15"
        MonthDay mdRegex = StringConversions.toMonthDay("04-15", converter);
        assertEquals(MonthDay.of(4, 15), mdRegex);

        // 3. ZonedDateTime fallback – a full ISO‑8601 date‑time string
        MonthDay mdZdt = StringConversions.toMonthDay("2023-04-15T12:34:56Z", converter);
        assertEquals(MonthDay.of(4, 15), mdZdt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToMonthDayInvalidInputThrowsException() {
        Converter converter = mockConverterWithUtc();

        // 4. Completely unparsable string – should throw IllegalArgumentException
        StringConversions.toMonthDay("invalid", converter);
    }
}

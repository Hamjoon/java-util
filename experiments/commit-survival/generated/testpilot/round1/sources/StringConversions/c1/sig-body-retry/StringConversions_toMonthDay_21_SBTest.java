package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringConversions#toMonthDay(Object, Converter)}.
 */
public class StringConversions_toMonthDay_21_SBTest {

    @Test
    public void testToMonthDay() {
        // Mock a Converter that returns a UTC ZoneId via its options.
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // 1. ISO‑8601 month‑day string.
        MonthDay iso = StringConversions.toMonthDay("2023-04-15", converter);
        assertEquals(MonthDay.of(4, 15), iso);

        // 2. Fallback pattern MM/DD (the MM_DD regex in StringConversions).
        MonthDay regex = StringConversions.toMonthDay("04/15", converter);
        assertEquals(MonthDay.of(4, 15), regex);

        // 3. Completely invalid string – should result in an IllegalArgumentException.
        try {
            StringConversions.toMonthDay("invalid-date", converter);
            fail("Expected IllegalArgumentException for an unparsable month‑day string");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to extract Month-Day"));
        }
    }
}
